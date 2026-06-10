package com.openclaw.controller;

import com.openclaw.service.MesDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/mesdata")
public class MesDataController {

    @Autowired
    private MesDataService mesDataService;

    /** 触发同步：查 YPEG_F → 查 YPEH_F/YMCA_F → UPSERT CYMZZ_F */
    @PostMapping("/sync")
    public ResponseEntity<Map<String, Object>> sync() {
        return ResponseEntity.ok(mesDataService.syncTodayData());
    }

    /** 查询 CYMZZ_F 展示数据 */
    @GetMapping("/cymzzf")
    public ResponseEntity<Map<String, Object>> getCymzzf() {
        return ResponseEntity.ok(mesDataService.getCymzzfData());
    }

    /** 更新单行：总数量 / 颜色种数 / 备用字段1 / 备用字段2 */
    @PutMapping("/cymzzf")
    public ResponseEntity<Map<String, Object>> updateCymzzf(@RequestBody Map<String, Object> body) {
        String  docNo      = (String) body.get("cymzzdocno");
        int     count      = body.get("cymzzcount")      != null ? ((Number) body.get("cymzzcount")).intValue()      : 0;
        int     colorCount = body.get("cymzzcolorcount") != null ? ((Number) body.get("cymzzcolorcount")).intValue() : 0;
        String  field001   = body.get("cymzz001") != null ? String.valueOf(body.get("cymzz001")) : "";
        String  field002   = body.get("cymzz002") != null ? String.valueOf(body.get("cymzz002")) : "";
        return ResponseEntity.ok(mesDataService.updateRow(docNo, count, colorCount, field001, field002));
    }
}
