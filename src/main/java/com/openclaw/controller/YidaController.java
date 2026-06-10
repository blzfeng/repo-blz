package com.openclaw.controller;

import com.openclaw.service.YidaApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 钉钉宜搭数据查询接口
 * 基路径：/api/yida
 *
 * <pre>
 * GET /api/yida/                          服务状态
 * GET /api/yida/training?date=            培训表 JSON（单日）
 * GET /api/yida/training/range            培训表 JSON（日期范围）
 * GET /api/yida/audit?date=               稽核表 JSON
 * GET /api/yida/green-audit?date=         绿享稽核表 JSON
 * GET /api/yida/employee-info             员工信息 JSON（全量）
 * GET /api/yida/employee-info/all         员工信息 JSON（全量，别名）
 * </pre>
 */
@RestController
@RequestMapping("/api/yida")
public class YidaController {

    @Autowired
    private YidaApiService yidaApiService;

    // ==================== 服务状态 ====================

    @GetMapping({"", "/"})
    public ResponseEntity<Map<String, Object>> index() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("name",        "培训数据查询 API (Java)");
        info.put("version",     "1.0");
        info.put("status",      "running");
        info.put("port",        8097);
        info.put("description", "按修改时间（modifiedTimeGMT）筛选宜搭表单数据");

        Map<String, String> usage = new LinkedHashMap<>();
        usage.put("培训表 JSON",      "/api/yida/training?date=2026-04-30");
        usage.put("培训表范围 JSON",  "/api/yida/training/range?start_date=2026-05-01&end_date=2026-05-24");
        usage.put("稽核表 JSON",      "/api/yida/audit?date=2026-04-30");
        usage.put("绿享稽核表 JSON",  "/api/yida/green-audit?date=2026-04-30");
        usage.put("员工信息 JSON",    "/api/yida/employee-info");
        info.put("usage", usage);
        return ResponseEntity.ok(info);
    }

    // ==================== 培训表（单日） ====================

    @GetMapping("/training")
    public ResponseEntity<Map<String, Object>> getTrainingData(@RequestParam String date) {
        if (date == null || date.trim().isEmpty()) {
            return badRequest("缺少参数 date，格式: YYYY-MM-DD");
        }
        return ResponseEntity.ok(yidaApiService.getTrainingData(date));
    }

    // ==================== 培训表（日期范围） ====================

    @GetMapping("/training/range")
    public ResponseEntity<Map<String, Object>> getTrainingDataRange(
            @RequestParam(defaultValue = "2026-05-01") String start_date,
            @RequestParam(defaultValue = "2026-05-31") String end_date) {
        return ResponseEntity.ok(yidaApiService.getTrainingDataRange(start_date, end_date));
    }

    // ==================== 稽核表 ====================

    @GetMapping("/audit")
    public ResponseEntity<Map<String, Object>> getAuditData(@RequestParam String date) {
        if (date == null || date.trim().isEmpty()) {
            return badRequest("缺少参数 date，格式: YYYY-MM-DD");
        }
        return ResponseEntity.ok(yidaApiService.getAuditData(date));
    }

    // ==================== 绿享稽核表 ====================

    @GetMapping("/green-audit")
    public ResponseEntity<Map<String, Object>> getGreenAuditData(@RequestParam String date) {
        if (date == null || date.trim().isEmpty()) {
            return badRequest("缺少参数 date，格式: YYYY-MM-DD");
        }
        return ResponseEntity.ok(yidaApiService.getGreenAuditData(date));
    }

    // ==================== 员工信息表 ====================

    @GetMapping("/employee-info")
    public ResponseEntity<Map<String, Object>> getEmployeeInfoData() {
        return ResponseEntity.ok(yidaApiService.getEmployeeInfoData());
    }

    @GetMapping("/employee-info/all")
    public ResponseEntity<Map<String, Object>> getAllEmployeeInfoData() {
        return ResponseEntity.ok(yidaApiService.getEmployeeInfoData());
    }

    // ==================== 工具 ====================

    private ResponseEntity<Map<String, Object>> badRequest(String msg) {
        Map<String, Object> err = new LinkedHashMap<>();
        err.put("error", msg);
        return ResponseEntity.badRequest().body(err);
    }
}