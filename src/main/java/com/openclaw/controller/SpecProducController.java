package com.openclaw.controller;

import com.openclaw.entity.mysql.CMonthStatus;
import com.openclaw.entity.mysql.CWeekZhibiao;
import com.openclaw.service.SpecProducService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 专项生产 CRUD 接口
 * 表1：CWEEKZHIBIAO  - 周度指标达成表（主键 XUHAO）
 * 表2：CMONTHSTATUS  - 1-12月现状表（主键 ID）
 */
@RestController
@RequestMapping("/api/spec")
public class SpecProducController {

    @Autowired
    private SpecProducService specProducService;

    // ==================== 周度指标达成表 ====================

    @GetMapping("/weekzhibiao")
    public ResponseEntity<Map<String, Object>> getAllWeekZhibiao() {
        return ResponseEntity.ok(specProducService.getAllWeekZhibiao());
    }

    @PostMapping("/weekzhibiao")
    public ResponseEntity<Map<String, Object>> addWeekZhibiao(@RequestBody CWeekZhibiao record) {
        return ResponseEntity.ok(specProducService.addWeekZhibiao(record));
    }

    @PutMapping("/weekzhibiao/{xuhao}")
    public ResponseEntity<Map<String, Object>> updateWeekZhibiao(
            @PathVariable Integer xuhao,
            @RequestBody CWeekZhibiao record) {
        return ResponseEntity.ok(specProducService.updateWeekZhibiao(xuhao, record));
    }

    @DeleteMapping("/weekzhibiao/{xuhao}")
    public ResponseEntity<Map<String, Object>> deleteWeekZhibiao(@PathVariable Integer xuhao) {
        return ResponseEntity.ok(specProducService.deleteWeekZhibiao(xuhao));
    }

    // ==================== 1-12月现状表 ====================

    @GetMapping("/monthstatus")
    public ResponseEntity<Map<String, Object>> getAllMonthStatus() {
        return ResponseEntity.ok(specProducService.getAllMonthStatus());
    }

    @PostMapping("/monthstatus")
    public ResponseEntity<Map<String, Object>> addMonthStatus(@RequestBody CMonthStatus record) {
        return ResponseEntity.ok(specProducService.addMonthStatus(record));
    }

    @PutMapping("/monthstatus/{id}")
    public ResponseEntity<Map<String, Object>> updateMonthStatus(
            @PathVariable Integer id,
            @RequestBody CMonthStatus record) {
        return ResponseEntity.ok(specProducService.updateMonthStatus(id, record));
    }

    @DeleteMapping("/monthstatus/{id}")
    public ResponseEntity<Map<String, Object>> deleteMonthStatus(@PathVariable Integer id) {
        return ResponseEntity.ok(specProducService.deleteMonthStatus(id));
    }
}
