package com.openclaw.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class MesDataService {

    private static final Logger log = LoggerFactory.getLogger(MesDataService.class);

    @Autowired
    @Qualifier("mesdataJdbcTemplate")
    private JdbcTemplate mesdataJdbcTemplate;

    // ── 要求1：查昨天批次单号（YPEGMODDT 为 TIMESTAMP，TO_TIMESTAMP 精确截取昨日范围，不含今天）
    private static final String SQL_QUERY_DOCNOS =
            "SELECT YPEGDOCNO FROM MESDATA.YPEG_F " +
            "WHERE YPEGMODDT >= TO_TIMESTAMP(TO_CHAR(SYSDATE - 1, 'YYYY-MM-DD'), 'YYYY-MM-DD') " +
            "  AND YPEGMODDT <  TO_TIMESTAMP(TO_CHAR(SYSDATE,     'YYYY-MM-DD'), 'YYYY-MM-DD') " +
            "  AND YPEGSTUS = 'Y'";

    // ── 要求2：按批次单号查汇总数据（? 出现 2 次：子查询 + 外层 WHERE）
    private static final String SQL_QUERY_COUNT =
            "SELECT EH.YPEHDOCNO, " +
            "       MAX(YPA.YPEA001) AS YPEA001, " +
            "       SUM(EH.YPEH003) AS CYMZZCOUNT, " +
            "       (SELECT COUNT(DISTINCT CA2.YMCA087) " +
            "          FROM MESDATA.YPEH_F EH2 " +
            "          LEFT JOIN MESDATA.YMCA_F CA2  ON CA2.YMCAENT   = EH2.YPEHENT " +
            "                                       AND CA2.YMCASITE  = EH2.YPEHSITE " +
            "                                       AND CA2.YMCADOCNO = EH2.YPEH001 " +
            "          LEFT JOIN MESDATA.YPEG_F YPG2 ON YPG2.YPEGDOCNO = EH2.YPEHDOCNO " +
            "          LEFT JOIN MESDATA.YPEA_F YPA2 ON YPA2.YPEADOCNO = YPG2.YPEG001 " +
            "         WHERE EH2.YPEHDOCNO = ? " +
            "           AND EH2.YPEHENT   = 10 " +
            "           AND EH2.YPEHSITE  = 'SY') AS CYMZZCOLORCOUNT " +
            "  FROM MESDATA.YPEH_F EH " +
            "  LEFT JOIN MESDATA.YMCA_F CA  ON CA.YMCAENT   = EH.YPEHENT " +
            "                              AND CA.YMCASITE  = EH.YPEHSITE " +
            "                              AND CA.YMCADOCNO = EH.YPEH001 " +
            "  LEFT JOIN MESDATA.YPEG_F YPG ON YPG.YPEGDOCNO = EH.YPEHDOCNO " +
            "  LEFT JOIN MESDATA.YPEA_F YPA ON YPA.YPEADOCNO = YPG.YPEG001 " +
            " WHERE EH.YPEHDOCNO = ? " +
            "   AND EH.YPEHENT   = 10 " +
            "   AND EH.YPEHSITE  = 'SY' " +
            " GROUP BY EH.YPEHDOCNO";

    // ── 要求3 & 4：Oracle MERGE — 存在则更新，不存在则插入
    // 参数顺序：(1)docNo-USING, (2)count-UPDATE, (3)colorCount-UPDATE, (4)ypea001-UPDATE,
    //           (5)docNo-INSERT, (6)count-INSERT, (7)colorCount-INSERT, (8)ypea001-INSERT
    private static final String SQL_MERGE =
            "MERGE INTO MESDATA.CYMZZ_F T " +
            "USING (SELECT ? AS CYMZZDOCNO FROM DUAL) S " +
            "ON (T.CYMZZDOCNO = S.CYMZZDOCNO " +
            "    AND T.CYMZZENT  = 10 " +
            "    AND T.CYMZZSITE = 'SY') " +
            "WHEN MATCHED THEN " +
            "  UPDATE SET T.CYMZZCOUNT      = ?, " +
            "             T.CYMZZCOLORCOUNT = ?, " +
            "             T.CYMZZ001        = ?, " +
            "             T.CYMZZDATE       = SYSTIMESTAMP " +
            "WHEN NOT MATCHED THEN " +
            "  INSERT (CYMZZENT, CYMZZSITE, CYMZZDOCNO, CYMZZCOUNT, CYMZZCOLORCOUNT, CYMZZ001, CYMZZ002, CYMZZDATE) " +
            "  VALUES (10, 'SY', ?, ?, ?, ?, '0', SYSTIMESTAMP)";

    /**
     * 同步当天数据：查 YPEG_F → 查 YPEH_F/YMCA_F → UPSERT CYMZZ_F
     */
    public Map<String, Object> syncTodayData() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            // 步骤1：获取当天批次单号
            List<String> docNos = mesdataJdbcTemplate.queryForList(SQL_QUERY_DOCNOS, String.class);
            result.put("totalDocNos", docNos.size());

            int successCount = 0;
            int skipCount    = 0;
            List<String> errors = new ArrayList<>();

            for (String docNo : docNos) {
                try {
                    // 步骤2：查汇总
                    List<Map<String, Object>> rows = mesdataJdbcTemplate.queryForList(
                            SQL_QUERY_COUNT, docNo, docNo);

                    if (rows.isEmpty()) {
                        log.debug("批次 {} 在 YPEH_F 中无记录，跳过", docNo);
                        skipCount++;
                        continue;
                    }

                    Map<String, Object> row       = rows.get(0);
                    int    count      = toInt(row.get("CYMZZCOUNT"));
                    int    colorCount = toInt(row.get("CYMZZCOLORCOUNT"));
                    String ypea001    = row.get("YPEA001") != null ? String.valueOf(row.get("YPEA001")) : "";

                    // 步骤3/4：UPSERT
                    mesdataJdbcTemplate.update(SQL_MERGE,
                            docNo,                              // USING
                            count, colorCount, ypea001,         // UPDATE SET
                            docNo, count, colorCount, ypea001); // INSERT VALUES
                    successCount++;
                    log.debug("批次 {} 同步成功，count={}, colorCount={}", docNo, count, colorCount);

                } catch (Exception e) {
                    log.error("批次 {} 同步失败: {}", docNo, e.getMessage());
                    errors.add(docNo + " → " + e.getMessage());
                }
            }

            result.put("status",       errors.isEmpty() ? "success" : "partial");
            result.put("successCount", successCount);
            result.put("skipCount",    skipCount);
            if (!errors.isEmpty()) result.put("errors", errors);

        } catch (Exception e) {
            log.error("同步失败", e);
            result.put("status",  "error");
            result.put("message", "同步失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 查询 CYMZZ_F 全部数据
     */
    public Map<String, Object> getCymzzfData() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<Map<String, Object>> data = mesdataJdbcTemplate.queryForList(
                    "SELECT CYMZZENT, CYMZZSITE, CYMZZDOCNO, CYMZZCOUNT, " +
                    "       CYMZZCOLORCOUNT, CYMZZ001, CYMZZ002, " +
                    "       TO_CHAR(CYMZZDATE, 'YYYY-MM-DD HH24:MI:SS') AS CYMZZDATE " +
                    "  FROM MESDATA.CYMZZ_F " +
                    " WHERE CYMZZDATE >= TRUNC(SYSDATE) " +
                    " ORDER BY CYMZZDATE DESC");
            result.put("status", "success");
            result.put("count",  data.size());
            result.put("data",   data);
        } catch (Exception e) {
            log.error("查询 CYMZZ_F 失败", e);
            result.put("status",  "error");
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 更新单行：CYMZZCOUNT / CYMZZCOLORCOUNT / CYMZZ001 / CYMZZ002
     */
    public Map<String, Object> updateRow(String docNo, Integer count, Integer colorCount,
                                         String field001, String field002) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int rows = mesdataJdbcTemplate.update(
                    "UPDATE MESDATA.CYMZZ_F " +
                    "   SET CYMZZCOUNT      = ?, " +
                    "       CYMZZCOLORCOUNT = ?, " +
                    "       CYMZZ001        = ?, " +
                    "       CYMZZ002        = ?, " +
                    "       CYMZZDATE       = SYSTIMESTAMP " +
                    " WHERE CYMZZDOCNO = ? " +
                    "   AND CYMZZENT   = 10 " +
                    "   AND CYMZZSITE  = 'SY'",
                    count, colorCount, field001, field002, docNo);
            result.put("status",  rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "保存成功" : "未找到对应记录（CYMZZDOCNO=" + docNo + "）");
        } catch (Exception e) {
            log.error("更新 CYMZZ_F 失败, docNo={}", docNo, e);
            result.put("status",  "error");
            result.put("message", "保存失败: " + e.getMessage());
        }
        return result;
    }

    private int toInt(Object val) {
        if (val == null) return 0;
        return ((Number) val).intValue();
    }
}
