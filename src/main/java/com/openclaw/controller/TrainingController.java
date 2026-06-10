package com.openclaw.controller;

import com.openclaw.entity.mysql.AbcRyGangWei;
import com.openclaw.entity.mysql.CBanZuPeiXunPXFGL;
import com.openclaw.entity.mysql.CJiHeJiaoLianZhiXing;
import com.openclaw.entity.mysql.CjiaoLianZhiXing;
import com.openclaw.service.TrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import java.util.Map;

/**
 * 培训教练执行 CRUD 接口
 * 表1：CJIAOLIAN_ZHIXING   - 一对一培训教练执行（主键 XUHAO）
 * 表2：CJIHEJIAOLIAN_ZHIXING - 稽核教练执行（主键 ID）
 */
@RestController
@RequestMapping("/api")
public class TrainingController {

    @Autowired
    private TrainingService trainingService;

    @Autowired
    @Qualifier("mysqlJdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    /** 诊断：查当前库行数+列名，以及 information_schema 中所有包含这两张表的库 */
    @GetMapping("/training/diagnose")
    public ResponseEntity<Map<String, Object>> diagnose() {
        Map<String, Object> result = new java.util.LinkedHashMap<>();

        // 当前连接的数据库
        try {
            String db = jdbcTemplate.queryForObject("SELECT DATABASE()", String.class);
            result.put("currentDatabase", db);
        } catch (Exception e) {
            result.put("currentDatabase", "unknown: " + e.getMessage());
        }

        // 在 information_schema 找全部含目标表名的 schema 及行数估算
        try {
            java.util.List<java.util.Map<String, Object>> schemas = jdbcTemplate.queryForList(
                "SELECT TABLE_SCHEMA, TABLE_NAME, TABLE_ROWS " +
                "FROM information_schema.TABLES " +
                "WHERE TABLE_NAME IN ('CJIAOLIAN_ZHIXING','CJIHEJIAOLIAN_ZHIXING') " +
                "ORDER BY TABLE_SCHEMA, TABLE_NAME");
            result.put("allSchemasWithTable", schemas);
        } catch (Exception e) {
            result.put("allSchemasWithTable", "error: " + e.getMessage());
        }

        // 列出 xxl_job 库中所有表
        try {
            java.util.List<java.util.Map<String, Object>> xxlTables = jdbcTemplate.queryForList(
                "SELECT TABLE_NAME, TABLE_ROWS FROM information_schema.TABLES " +
                "WHERE TABLE_SCHEMA = 'xxl_job' ORDER BY TABLE_NAME");
            result.put("xxljobTables", xxlTables);
        } catch (Exception e) {
            result.put("xxljobTables", "error: " + e.getMessage());
        }

        // 当前库中的实际行数和列名
        for (String table : new String[]{"CJIAOLIAN_ZHIXING", "CJIHEJIAOLIAN_ZHIXING"}) {
            Map<String, Object> info = new java.util.LinkedHashMap<>();
            try {
                Integer cnt = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
                info.put("count", cnt);
                java.util.List<java.util.Map<String, Object>> rows =
                    jdbcTemplate.queryForList("SELECT * FROM " + table + " LIMIT 1");
                info.put("columns", rows.isEmpty() ? java.util.Collections.emptyList()
                    : new java.util.ArrayList<>(rows.get(0).keySet()));
                info.put("sample", rows);
            } catch (Exception e) {
                info.put("error", e.getMessage());
            }
            result.put(table, info);
        }
        return ResponseEntity.ok(result);
    }

    // ==================== 一对一培训教练执行 ====================

    /** 查询全部 */
    @GetMapping("/jiaolian")
    public ResponseEntity<Map<String, Object>> getAllJiaoLian() {
        return ResponseEntity.ok(trainingService.getAllJiaoLian());
    }

    /** 新增 */
    @PostMapping("/jiaolian")
    public ResponseEntity<Map<String, Object>> addJiaoLian(@RequestBody CjiaoLianZhiXing record) {
        return ResponseEntity.ok(trainingService.addJiaoLian(record));
    }

    /** 修改（按 XUHAO） */
    @PutMapping("/jiaolian/{xuhao}")
    public ResponseEntity<Map<String, Object>> updateJiaoLian(
            @PathVariable Long xuhao,
            @RequestBody CjiaoLianZhiXing record) {
        return ResponseEntity.ok(trainingService.updateJiaoLan(xuhao, record));
    }

    /** 删除（按 XUHAO） */
    @DeleteMapping("/jiaolian/{xuhao}")
    public ResponseEntity<Map<String, Object>> deleteJiaoLian(@PathVariable Long xuhao) {
        return ResponseEntity.ok(trainingService.deleteJiaoLian(xuhao));
    }

    /** 批量删除（按 XUHAO 列表） */
    @DeleteMapping("/jiaolian/batch")
    public ResponseEntity<Map<String, Object>> batchDeleteJiaoLian(@RequestBody List<Long> xuhaos) {
        return ResponseEntity.ok(trainingService.batchDeleteJiaoLian(xuhaos));
    }

    /** Excel 导入 */
    @PostMapping("/jiaolian/import")
    public ResponseEntity<Map<String, Object>> importJiaoLian(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(trainingService.importJiaoLianFromExcel(file));
    }

    // ==================== 稽核教练执行 ====================

    /** 查询全部 */
    @GetMapping("/jihejiaolian")
    public ResponseEntity<Map<String, Object>> getAllJiHe() {
        return ResponseEntity.ok(trainingService.getAllJiHe());
    }

    /** 新增 */
    @PostMapping("/jihejiaolian")
    public ResponseEntity<Map<String, Object>> addJiHe(@RequestBody CJiHeJiaoLianZhiXing record) {
        return ResponseEntity.ok(trainingService.addJiHe(record));
    }

    /** 修改（按 ID） */
    @PutMapping("/jihejiaolian/{id}")
    public ResponseEntity<Map<String, Object>> updateJiHe(
            @PathVariable Long id,
            @RequestBody CJiHeJiaoLianZhiXing record) {
        return ResponseEntity.ok(trainingService.updateJiHe(id, record));
    }

    /** 删除（按 ID） */
    @DeleteMapping("/jihejiaolian/{id}")
    public ResponseEntity<Map<String, Object>> deleteJiHe(@PathVariable Long id) {
        return ResponseEntity.ok(trainingService.deleteJiHe(id));
    }

    /** 批量删除（按 ID 列表） */
    @DeleteMapping("/jihejiaolian/batch")
    public ResponseEntity<Map<String, Object>> batchDeleteJiHe(@RequestBody List<Long> ids) {
        return ResponseEntity.ok(trainingService.batchDeleteJiHe(ids));
    }

    /** Excel 导入 */
    @PostMapping("/jihejiaolian/import")
    public ResponseEntity<Map<String, Object>> importJiHe(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(trainingService.importJiHeFromExcel(file));
    }

    // ==================== 班组培训PX付给管理 ====================

    /** 查询全部 */
    @GetMapping("/banzupeixun")
    public ResponseEntity<Map<String, Object>> getAllBanZu() {
        return ResponseEntity.ok(trainingService.getAllBanZu());
    }

    /** 新增 */
    @PostMapping("/banzupeixun")
    public ResponseEntity<Map<String, Object>> addBanZu(@RequestBody CBanZuPeiXunPXFGL record) {
        return ResponseEntity.ok(trainingService.addBanZu(record));
    }

    /** 修改（按 ID） */
    @PutMapping("/banzupeixun/{id}")
    public ResponseEntity<Map<String, Object>> updateBanZu(
            @PathVariable Integer id,
            @RequestBody CBanZuPeiXunPXFGL record) {
        return ResponseEntity.ok(trainingService.updateBanZu(id, record));
    }

    /** 删除（按 ID） */
    @DeleteMapping("/banzupeixun/{id}")
    public ResponseEntity<Map<String, Object>> deleteBanZu(@PathVariable Integer id) {
        return ResponseEntity.ok(trainingService.deleteBanZu(id));
    }

    /** 批量删除（按 ID 列表） */
    @DeleteMapping("/banzupeixun/batch")
    public ResponseEntity<Map<String, Object>> batchDeleteBanZu(@RequestBody List<Integer> ids) {
        return ResponseEntity.ok(trainingService.batchDeleteBanZu(ids));
    }

    /** Excel 导入 */
    @PostMapping("/banzupeixun/import")
    public ResponseEntity<Map<String, Object>> importBanZu(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(trainingService.importBanZuFromExcel(file));
    }

    // ==================== 岗位管理 ABCRYGANGWEI ====================

    @GetMapping("/abcrygangwei")
    public ResponseEntity<Map<String, Object>> getAllAbcRyGangWei() {
        return ResponseEntity.ok(trainingService.getAllAbcRyGangWei());
    }

    @PostMapping("/abcrygangwei")
    public ResponseEntity<Map<String, Object>> addAbcRyGangWei(@RequestBody AbcRyGangWei record) {
        return ResponseEntity.ok(trainingService.addAbcRyGangWei(record));
    }

    @PutMapping("/abcrygangwei/{xuhao}")
    public ResponseEntity<Map<String, Object>> updateAbcRyGangWei(
            @PathVariable Integer xuhao,
            @RequestBody AbcRyGangWei record) {
        return ResponseEntity.ok(trainingService.updateAbcRyGangWei(xuhao, record));
    }

    @DeleteMapping("/abcrygangwei/{xuhao}")
    public ResponseEntity<Map<String, Object>> deleteAbcRyGangWei(@PathVariable Integer xuhao) {
        return ResponseEntity.ok(trainingService.deleteAbcRyGangWei(xuhao));
    }

    @DeleteMapping("/abcrygangwei/batch")
    public ResponseEntity<Map<String, Object>> batchDeleteAbcRyGangWei(@RequestBody List<Integer> ids) {
        return ResponseEntity.ok(trainingService.batchDeleteAbcRyGangWei(ids));
    }

    @PostMapping("/abcrygangwei/import")
    public ResponseEntity<Map<String, Object>> importAbcRyGangWei(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(trainingService.importAbcRyGangWeiFromExcel(file));
    }
}
