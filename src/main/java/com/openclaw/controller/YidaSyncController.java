package com.openclaw.controller;

import com.openclaw.service.YidaSyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 宜搭数据同步触发接口（异步，立即返回 jobId）
 * 基路径：/api/yida/sync
 *
 * <pre>
 * POST /api/yida/sync/hmc                       触发员工花名册刷新（对应 HMC.py）
 * POST /api/yida/sync/jh?date=YYYY-MM-DD        触发稽核数据追加（对应 JH.py）
 * POST /api/yida/sync/lvjh?date=YYYY-MM-DD      触发绿享稽核追加（对应 LVJH.py）
 * POST /api/yida/sync/onetoone?date=YYYY-MM-DD  触发培训数据追加（对应 ONETOONE.py）
 *
 * GET  /api/yida/sync/status                    查询所有任务状态（最近 100 条）
 * GET  /api/yida/sync/status/{jobId}            查询指定任务状态
 * </pre>
 *
 * <p>所有 POST 接口立即返回 jobId，实际同步在后台线程中执行，不存在客户端超时问题。</p>
 */
@RestController
@RequestMapping("/api/yida/sync")
public class YidaSyncController {

    @Autowired
    private YidaSyncService yidaSyncService;

    // ==================== 触发接口（异步，立即返回）====================

    /**
     * 触发员工花名册全量刷新
     * 写入表：cweifugai_ry（TRUNCATE + INSERT）
     */
    @PostMapping("/hmc")
    public ResponseEntity<Map<String, Object>> syncHmc() {
        return ResponseEntity.ok(yidaSyncService.triggerHmc());
    }

    /**
     * 触发稽核数据按日期追加
     * 写入表：cjihedetail_data（APPEND）
     */
    @PostMapping("/jh")
    public ResponseEntity<Map<String, Object>> syncJh(@RequestParam String date) {
        if (date == null || date.trim().isEmpty()) return badRequest("缺少参数 date，格式: YYYY-MM-DD");
        return ResponseEntity.ok(yidaSyncService.triggerJh(date));
    }

    /**
     * 触发绿享稽核数据按日期追加
     * 写入表：cjihedetail_data（APPEND）
     */
    @PostMapping("/lvjh")
    public ResponseEntity<Map<String, Object>> syncLvjh(@RequestParam String date) {
        if (date == null || date.trim().isEmpty()) return badRequest("缺少参数 date，格式: YYYY-MM-DD");
        return ResponseEntity.ok(yidaSyncService.triggerLvjh(date));
    }

    /**
     * 触发培训数据按日期追加
     * 写入表：cpeixun_data（APPEND）
     */
    @PostMapping("/onetoone")
    public ResponseEntity<Map<String, Object>> syncOnetoone(@RequestParam String date) {
        if (date == null || date.trim().isEmpty()) return badRequest("缺少参数 date，格式: YYYY-MM-DD");
        return ResponseEntity.ok(yidaSyncService.triggerOnetoone(date));
    }

    // ==================== 状态查询（轮询用）====================

    /**
     * 查询所有任务状态（最近 100 条，最新的在前）
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getAllStatus() {
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("jobs", yidaSyncService.getJobStatuses());
        return ResponseEntity.ok(resp);
    }

    /**
     * 查询指定任务状态
     */
    @GetMapping("/status/{jobId}")
    public ResponseEntity<Map<String, Object>> getStatus(@PathVariable String jobId) {
        return ResponseEntity.ok(yidaSyncService.getJobStatus(jobId));
    }

    // ==================== 工具 ====================

    private ResponseEntity<Map<String, Object>> badRequest(String msg) {
        Map<String, Object> err = new LinkedHashMap<>();
        err.put("error", msg);
        return ResponseEntity.badRequest().body(err);
    }
}