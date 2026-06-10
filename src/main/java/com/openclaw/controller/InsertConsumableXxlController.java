package com.openclaw.controller;

import com.openclaw.service.InsertConsumableXxlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * insertConsumableXxl 表的增查接口
 */
@RestController
@RequestMapping("/api/consumable")
public class InsertConsumableXxlController {

    @Autowired
    private InsertConsumableXxlService insertConsumableXxlService;

    /**
     * GET /api/consumable/columns
     * 查询 insertConsumableXxl 表的字段名和字段类型
     */
    @GetMapping("/columns")
    public ResponseEntity<Map<String, Object>> getTableColumns() {
        return ResponseEntity.ok(insertConsumableXxlService.getTableColumns());
    }

    /**
     * POST /api/consumable/insert
     * 批量新增数据到 insertConsumableXxl 表，同一批次共享 rowid
     * Body (JSON 数组):
     * [{
     *   "DocType":  "xxx",
     *   "stcode":   "xxx",
     *   "stname":   "xxx",
     *   "HDMemo":   "xxx",
     *   "matcode":  "xxx",
     *   "Digit":    1.0
     * }]
     */
    @PostMapping("/insert")
    public ResponseEntity<Map<String, Object>> insertData(@RequestBody List<Map<String, Object>> body) {
        Map<String, Object> result = insertConsumableXxlService.insertBatch(body);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/consumable/query?stcode=xxx&matcode=xxx
     * 根据 stcode 和 matcode 查询数据，返回 JSON 格式
     */
    @GetMapping("/query")
    public ResponseEntity<Map<String, Object>> queryData(
            @RequestParam(required = false, defaultValue = "") String stcode,
            @RequestParam(required = false, defaultValue = "") String matcode) {
        return ResponseEntity.ok(insertConsumableXxlService.queryByStcodeAndMatcode(stcode, matcode));
    }
}
