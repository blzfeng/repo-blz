package com.openclaw.controller;

import com.openclaw.service.CmkaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 多能工技能配置接口
 * 对应 MES：CYMI020（多能工技能配置）
 */
@RestController
@RequestMapping("/api/cmka")
public class CmkaController {

    @Autowired
    private CmkaService cmkaService;

    /**
     * 查询或新增
     * 先按主键查询是否已存在，有则返回"数据已存在"，无则自动新增
     *
     * POST /api/cmka
     * Body:
     * {
     *   "cmkaud001": "A001",    员工编号（必填）
     *   "cmkaud002": "J001",    作业编号（必填）
     *   "cmkaud003": "Y",       主机手，默认 Y
     *   "cmkaud004": "",        备注
     *   "cmkaud005": "",        允许多登录
     *   "cmkastus":  "Y",       有效否，默认 Y
     *   "CMKAMODID": "admin",   操作人账号 → CMKACRTID
     *   "CMKACRTDP": "D001"     操作人部门 → CMKACRTDP
     * }
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> submit(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(cmkaService.queryOrInsert(body));
    }
}