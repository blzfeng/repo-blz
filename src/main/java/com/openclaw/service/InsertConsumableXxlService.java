package com.openclaw.service;

import com.openclaw.entity.sqlserver.InsertConsumableXxl;
import com.openclaw.mapper.sqlserver.InsertConsumableXxlMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class InsertConsumableXxlService {

    private static final String FIXED_CALLINTYPENAME = "配装车间";

    @Autowired
    private InsertConsumableXxlMapper insertConsumableXxlMapper;

    /** 查询 insertConsumableXxl 表的字段和类型 */
    public Map<String, Object> getTableColumns() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<Map<String, Object>> columns = insertConsumableXxlMapper.getTableColumns();
            result.put("status", "success");
            result.put("count", columns.size());
            result.put("columns", columns);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "查询表结构失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 新增数据到 insertConsumableXxl 表
     * uniqueCode_anzhuang 和 rowid 随机生成不重复，DocDate 为实时日期，callintypename 固定
     */
    @Transactional("sqlserverTransactionManager")
    public Map<String, Object> insertData(String docType, String stcode, String stname,
                                          String hdMemo, String matcode, Double digit) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            InsertConsumableXxl entity = new InsertConsumableXxl();
            entity.setUniqueCodeAnzhuang(UUID.randomUUID().toString().replace("-", ""));
            entity.setDocDate(new Date());
            entity.setRowid(UUID.randomUUID().toString().replace("-", ""));
            entity.setCallintypename(FIXED_CALLINTYPENAME);
            entity.setDocType(docType);
            entity.setStcode(stcode);
            entity.setStname(stname);
            entity.setHdMemo(hdMemo);
            entity.setMatcode(matcode);
            entity.setDigit(digit);

            int rows = insertConsumableXxlMapper.insertData(entity);
            insertConsumableXxlMapper.callSpCreate1304Form(entity.getRowid());
            result.put("status", "success");
            result.put("affectedRows", rows);
            result.put("uniqueCodeAnzhuang", entity.getUniqueCodeAnzhuang());
            result.put("rowid", entity.getRowid());
            result.put("docDate", entity.getDocDate());
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "插入数据失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 批量新增数据到 insertConsumableXxl 表
     * 同一批次共享 rowid 和 DocDate，每行独立 uniqueCode_anzhuang，callintypename 固定
     * 全部插入成功后调用一次存储过程 sp_create1304form_claw
     */
    private static final String DOC_TYPE_INTERNAL_OUT = "内部领用出库";
    private static final String DOC_TYPE_RETURN       = "领料退回";

    @Transactional("sqlserverTransactionManager")
    public Map<String, Object> insertBatch(List<Map<String, Object>> items) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            if (items == null || items.isEmpty()) {
                result.put("status", "error");
                result.put("message", "数据列表不能为空");
                return result;
            }

            String docType = (String) items.get(0).get("DocType");
            if (!DOC_TYPE_INTERNAL_OUT.equals(docType) && !DOC_TYPE_RETURN.equals(docType)) {
                result.put("status", "error");
                result.put("message", "不支持的 DocType：" + docType
                        + "，仅支持「" + DOC_TYPE_INTERNAL_OUT + "」或「" + DOC_TYPE_RETURN + "」");
                return result;
            }

            String sharedRowid = UUID.randomUUID().toString().replace("-", "");
            Date sharedDocDate = new Date();
            int totalRows = 0;

            for (Map<String, Object> item : items) {
                InsertConsumableXxl entity = new InsertConsumableXxl();
                entity.setUniqueCodeAnzhuang(UUID.randomUUID().toString().replace("-", ""));
                entity.setDocDate(sharedDocDate);
                entity.setRowid(sharedRowid);
                entity.setCallintypename(FIXED_CALLINTYPENAME);
                entity.setDocType((String) item.get("DocType"));
                entity.setStcode((String) item.get("stcode"));
                entity.setStname((String) item.get("stname"));
                entity.setHdMemo((String) item.get("HDMemo"));
                entity.setMatcode((String) item.get("matcode"));
                entity.setDigit(item.get("Digit") != null
                        ? Double.parseDouble(item.get("Digit").toString()) : null);

                totalRows += insertConsumableXxlMapper.insertData(entity);
            }

            if (DOC_TYPE_INTERNAL_OUT.equals(docType)) {
                insertConsumableXxlMapper.callSpCreate1304Form(sharedRowid);
            } else {
                insertConsumableXxlMapper.callSpCreate1105Form(sharedRowid);
            }

            result.put("status", "success");
            result.put("totalRows", totalRows);
            result.put("rowid", sharedRowid);
            result.put("docDate", sharedDocDate);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "批量插入数据失败: " + e.getMessage());
        }
        return result;
    }

    /** 根据 stcode 和 matcode 查询数据，返回 JSON 格式 */
    public Map<String, Object> queryByStcodeAndMatcode(String stcode, String matcode) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            if ((stcode == null || stcode.isEmpty()) && (matcode == null || matcode.isEmpty())) {
                result.put("status", "error");
                result.put("message", "stcode 和 matcode 不能同时为空");
                return result;
            }
            List<InsertConsumableXxl> data = insertConsumableXxlMapper.queryByStcodeAndMatcode(stcode, matcode);
            result.put("status", "success");
            result.put("count", data.size());
            result.put("data", data);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "查询数据失败: " + e.getMessage());
        }
        return result;
    }
}
