package com.openclaw.controller;

import com.openclaw.service.SkillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Test Controller - Provides API endpoints for testing multi-datasource functionality
 */
@RestController
@RequestMapping("/api")
public class SkillController {

    @Autowired
    private SkillService skillService;

    /*测试接口编写*/

    /** GET /api/test 或 GET /api/test/all — 查询三个数据库并合并返回（前端页面使用 /all） */
    @GetMapping({"/test", "/test/all"})
    public ResponseEntity<Map<String, Object>> testAllDataSources() {
        Map<String, Object> result = skillService.getAllData();
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/test/mysql
     * Test MySQL datasource only
     */
    @GetMapping("/test/mysql")
    public ResponseEntity<Map<String, Object>> testMySQL() {
        Map<String, Object> result = skillService.getMySQLData();
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/test/oracle
     * Test Oracle datasource only
     */
    @GetMapping("/test/oracle")
    public ResponseEntity<Map<String, Object>> testOracle() {
        Map<String, Object> result = skillService.getOracleData();
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/test/sqlserver
     * Test SQL Server datasource only
     */
    @GetMapping("/test/sqlserver")
    public ResponseEntity<Map<String, Object>> testSqlServer() {
        Map<String, Object> result = skillService.getSqlServerData();
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/health
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "openclaw_skill_All");
        response.put("version", "1.0.0");
        return ResponseEntity.ok(response);
    }

    /*正式接口编写*/
    @GetMapping("/data_analysis/sqlserver")
    public ResponseEntity<Map<Object, Object>> Data_Analysis_Table() {
        Map<Object, Object> result = skillService.Data_Analysis_Table();
        return ResponseEntity.ok(result);
    }

    @RequestMapping("/querywuliaoinfo")
    public ResponseEntity<Map<Object, Object>> querywuliaoinfo(
            @RequestParam(required = false, defaultValue = "") String matcode,
            @RequestParam(required = false, defaultValue = "") String matname) {
        Map<Object, Object> result = skillService.queryWuLiaoInfo(matcode, matname);
        return ResponseEntity.ok(result);
    }

}
