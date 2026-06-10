package com.openclaw.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class CmkaService {

    private static final Logger log = LoggerFactory.getLogger(CmkaService.class);

    @Autowired
    @Qualifier("mesdataJdbcTemplate")
    private JdbcTemplate mesdataJdbcTemplate;

    private static final String SQL_CHECK_REPEAT =
            "SELECT COUNT(*) FROM MESDATA.CMKA_F " +
            " WHERE CMKAENT  = 10 AND CMKASITE  = 'SY' " +
            "   AND CMKAUD001 = ? AND CMKAUD002 = ?";

    private static final String SQL_INSERT_CMKA =
            "INSERT INTO MESDATA.CMKA_F " +
            "  (CMKAENT, CMKASITE, CMKAUD001, CMKAUD002, CMKAUD003, " +
            "   CMKAUD004, CMKAUD005, CMKASTUS, CMKACRTID, CMKACRTDP, CMKACRTDT) " +
            "VALUES (10, 'SY', ?, ?, ?, ?, ?, ?, ?, ?, SYSTIMESTAMP)";

    /**
     * 先按主键（CMKAUD001 + CMKAUD002 + CMKAUD003）查询是否存在：
     *   存在 → 返回 status=exists，message=数据已存在
     *   不存在 → 自动新增，返回 status=success
     */
    @Transactional(transactionManager = "mesdataTransactionManager", rollbackFor = Exception.class)
    public Map<String, Object> queryOrInsert(Map<String, Object> body) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            String cmkaud001 = getString(body, "cmkaud001");
            String cmkaud002 = getString(body, "cmkaud002");
            String cmkacrtdp = getString(body, "CMKACRTDP");  // 申请开通部门（必填）

            if (cmkaud001.isEmpty() || cmkaud002.isEmpty() || cmkacrtdp.isEmpty()) {
                result.put("status", "error");
                result.put("message", "cmkaud001、cmkaud002、CMKACRTDP（申请开通部门）不能为空");
                writeLog(cmkaud001, cmkaud002, cmkacrtdp, getString(body, "CMKAMODID", ""), "error", "必填参数为空");
                return result;
            }

            // 1. 查询是否已存在（按 CMKAENT + CMKASITE + CMKAUD001 + CMKAUD002）
            Integer cnt = mesdataJdbcTemplate.queryForObject(
                    SQL_CHECK_REPEAT, Integer.class, cmkaud001, cmkaud002);
            if (cnt != null && cnt > 0) {
                result.put("status", "exists");
                result.put("message", "数据已存在");
                writeLog(cmkaud001, cmkaud002, cmkacrtdp, getString(body, "CMKAMODID", ""), "exists", "数据已存在，未重复插入");
                return result;
            }

            // 2. 不存在则新增
            mesdataJdbcTemplate.update(SQL_INSERT_CMKA,
                    cmkaud001,
                    cmkaud002,
                    getString(body, "cmkaud003", "Y"),
                    getString(body, "cmkaud004", ""),
                    getString(body, "cmkaud005", ""),
                    getString(body, "cmkastus",  "Y"),
                    getString(body, "CMKAMODID", ""),   // → CMKACRTID
                    getString(body, "CMKACRTDP", ""));  // → CMKACRTDP

            result.put("status", "success");
            result.put("message", "提交成功");
            writeLog(cmkaud001, cmkaud002, cmkacrtdp, getString(body, "CMKAMODID", ""), "success", "工位开通成功");
        } catch (Exception e) {
            log.error("queryOrInsert 失败", e);
            result.put("status", "error");
            result.put("message", "操作失败: " + e.getMessage());
            throw new RuntimeException(e);
        }
        return result;
    }

    private void writeLog(String cmkaud001, String cmkaud002, String cmkacrtdp,
                          String operator, String status, String message) {
        try {
            String logPath = System.getProperty("user.dir") + File.separator + "工位开通记录.txt";
            String line = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    + " | 员工编号:" + cmkaud001
                    + " | 作业编号:" + cmkaud002
                    + " | 部门:" + cmkacrtdp
                    + " | 操作人:" + operator
                    + " | 状态:" + status
                    + " | " + message
                    + System.lineSeparator();
            Files.write(Paths.get(logPath), line.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            log.error("写入工位开通记录失败", e);
        }
    }

    private String getString(Map<String, Object> body, String key) {
        Object val = body.get(key);
        return val != null ? String.valueOf(val).trim() : "";
    }

    private String getString(Map<String, Object> body, String key, String defaultVal) {
        String val = getString(body, key);
        return val.isEmpty() ? defaultVal : val;
    }
}