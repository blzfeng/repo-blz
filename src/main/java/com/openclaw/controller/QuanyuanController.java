package com.openclaw.controller;

import com.openclaw.entity.mysql.QyFactoryItem;
import com.openclaw.entity.mysql.QyProjectKpi;
import com.openclaw.service.QuanyuanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 全员管理 CRUD 接口
 * 表1：QY_PROJECT_KPI  - 项目指标达成现状（主键 ID）
 * 表2：QY_YI_CHANG     - 一厂（主键 ID）
 * 表3：QY_ER_CHANG     - 二厂（主键 ID）
 * 表4：QY_SAN_CHANG    - 三厂（主键 ID）
 * 表5：QY_LV_XIANG     - 绿享（主键 ID）
 */
@RestController
@RequestMapping("/api/qy")
public class QuanyuanController {

    @Autowired
    private QuanyuanService quanyuanService;

    // ==================== 列标题配置 ====================

    @GetMapping("/colconfig")
    public ResponseEntity<Map<String, Object>> getColConfig() {
        return ResponseEntity.ok(quanyuanService.getColConfig());
    }

    @PutMapping("/colconfig/{key}")
    public ResponseEntity<Map<String, Object>> saveColConfig(
            @PathVariable("key") String configKey,
            @RequestBody Map<String, String> body) {
        String value = body.get("value");
        if (value == null || value.trim().isEmpty()) {
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("status", "error");
            err.put("message", "值不能为空");
            return ResponseEntity.ok(err);
        }
        return ResponseEntity.ok(quanyuanService.saveColConfig(configKey, value.trim()));
    }

    // ==================== 项目指标达成现状 ====================

    @GetMapping("/projectkpi")
    public ResponseEntity<Map<String, Object>> getAllProjectKpi() {
        return ResponseEntity.ok(quanyuanService.getAllProjectKpi());
    }

    @PostMapping("/projectkpi")
    public ResponseEntity<Map<String, Object>> addProjectKpi(@RequestBody QyProjectKpi record) {
        return ResponseEntity.ok(quanyuanService.addProjectKpi(record));
    }

    @PutMapping("/projectkpi/{id}")
    public ResponseEntity<Map<String, Object>> updateProjectKpi(
            @PathVariable Integer id,
            @RequestBody QyProjectKpi record) {
        return ResponseEntity.ok(quanyuanService.updateProjectKpi(id, record));
    }

    @DeleteMapping("/projectkpi/{id}")
    public ResponseEntity<Map<String, Object>> deleteProjectKpi(@PathVariable Integer id) {
        return ResponseEntity.ok(quanyuanService.deleteProjectKpi(id));
    }

    @DeleteMapping("/projectkpi/batch")
    public ResponseEntity<Map<String, Object>> batchDeleteProjectKpi(@RequestBody List<Integer> ids) {
        return ResponseEntity.ok(quanyuanService.batchDeleteProjectKpi(ids));
    }

    // ==================== 一厂 ====================

    @GetMapping("/yichang")
    public ResponseEntity<Map<String, Object>> getAllYiChang() {
        return ResponseEntity.ok(quanyuanService.getAllYiChang());
    }

    @PostMapping("/yichang")
    public ResponseEntity<Map<String, Object>> addYiChang(@RequestBody QyFactoryItem record) {
        return ResponseEntity.ok(quanyuanService.addYiChang(record));
    }

    @PutMapping("/yichang/{id}")
    public ResponseEntity<Map<String, Object>> updateYiChang(
            @PathVariable Integer id,
            @RequestBody QyFactoryItem record) {
        return ResponseEntity.ok(quanyuanService.updateYiChang(id, record));
    }

    @DeleteMapping("/yichang/{id}")
    public ResponseEntity<Map<String, Object>> deleteYiChang(@PathVariable Integer id) {
        return ResponseEntity.ok(quanyuanService.deleteYiChang(id));
    }

    @DeleteMapping("/yichang/batch")
    public ResponseEntity<Map<String, Object>> batchDeleteYiChang(@RequestBody List<Integer> ids) {
        return ResponseEntity.ok(quanyuanService.batchDeleteYiChang(ids));
    }

    @PutMapping("/yichang/submit")
    public ResponseEntity<Map<String, Object>> submitYiChang() {
        return ResponseEntity.ok(quanyuanService.submitYiChang());
    }

    // ==================== 二厂 ====================

    @GetMapping("/erchang")
    public ResponseEntity<Map<String, Object>> getAllErChang() {
        return ResponseEntity.ok(quanyuanService.getAllErChang());
    }

    @PostMapping("/erchang")
    public ResponseEntity<Map<String, Object>> addErChang(@RequestBody QyFactoryItem record) {
        return ResponseEntity.ok(quanyuanService.addErChang(record));
    }

    @PutMapping("/erchang/{id}")
    public ResponseEntity<Map<String, Object>> updateErChang(
            @PathVariable Integer id,
            @RequestBody QyFactoryItem record) {
        return ResponseEntity.ok(quanyuanService.updateErChang(id, record));
    }

    @DeleteMapping("/erchang/{id}")
    public ResponseEntity<Map<String, Object>> deleteErChang(@PathVariable Integer id) {
        return ResponseEntity.ok(quanyuanService.deleteErChang(id));
    }

    @DeleteMapping("/erchang/batch")
    public ResponseEntity<Map<String, Object>> batchDeleteErChang(@RequestBody List<Integer> ids) {
        return ResponseEntity.ok(quanyuanService.batchDeleteErChang(ids));
    }

    @PutMapping("/erchang/submit")
    public ResponseEntity<Map<String, Object>> submitErChang() {
        return ResponseEntity.ok(quanyuanService.submitErChang());
    }

    // ==================== 三厂 ====================

    @GetMapping("/sanchang")
    public ResponseEntity<Map<String, Object>> getAllSanChang() {
        return ResponseEntity.ok(quanyuanService.getAllSanChang());
    }

    @PostMapping("/sanchang")
    public ResponseEntity<Map<String, Object>> addSanChang(@RequestBody QyFactoryItem record) {
        return ResponseEntity.ok(quanyuanService.addSanChang(record));
    }

    @PutMapping("/sanchang/{id}")
    public ResponseEntity<Map<String, Object>> updateSanChang(
            @PathVariable Integer id,
            @RequestBody QyFactoryItem record) {
        return ResponseEntity.ok(quanyuanService.updateSanChang(id, record));
    }

    @DeleteMapping("/sanchang/{id}")
    public ResponseEntity<Map<String, Object>> deleteSanChang(@PathVariable Integer id) {
        return ResponseEntity.ok(quanyuanService.deleteSanChang(id));
    }

    @DeleteMapping("/sanchang/batch")
    public ResponseEntity<Map<String, Object>> batchDeleteSanChang(@RequestBody List<Integer> ids) {
        return ResponseEntity.ok(quanyuanService.batchDeleteSanChang(ids));
    }

    @PutMapping("/sanchang/submit")
    public ResponseEntity<Map<String, Object>> submitSanChang() {
        return ResponseEntity.ok(quanyuanService.submitSanChang());
    }

    // ==================== 绿享 ====================

    @GetMapping("/lvxiang")
    public ResponseEntity<Map<String, Object>> getAllLvXiang() {
        return ResponseEntity.ok(quanyuanService.getAllLvXiang());
    }

    @PostMapping("/lvxiang")
    public ResponseEntity<Map<String, Object>> addLvXiang(@RequestBody QyFactoryItem record) {
        return ResponseEntity.ok(quanyuanService.addLvXiang(record));
    }

    @PutMapping("/lvxiang/{id}")
    public ResponseEntity<Map<String, Object>> updateLvXiang(
            @PathVariable Integer id,
            @RequestBody QyFactoryItem record) {
        return ResponseEntity.ok(quanyuanService.updateLvXiang(id, record));
    }

    @DeleteMapping("/lvxiang/{id}")
    public ResponseEntity<Map<String, Object>> deleteLvXiang(@PathVariable Integer id) {
        return ResponseEntity.ok(quanyuanService.deleteLvXiang(id));
    }

    @DeleteMapping("/lvxiang/batch")
    public ResponseEntity<Map<String, Object>> batchDeleteLvXiang(@RequestBody List<Integer> ids) {
        return ResponseEntity.ok(quanyuanService.batchDeleteLvXiang(ids));
    }

    @PutMapping("/lvxiang/submit")
    public ResponseEntity<Map<String, Object>> submitLvXiang() {
        return ResponseEntity.ok(quanyuanService.submitLvXiang());
    }
}
