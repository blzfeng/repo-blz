package com.openclaw.controller;

import com.openclaw.mapper.xxljob.XxlJobMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/work-station")
public class WorkStationController {

    @Autowired
    private XxlJobMapper xxlJobMapper;

    @Autowired
    @Qualifier("mesdataJdbcTemplate")
    private JdbcTemplate mesdataJdbcTemplate;

    /**
     * 工位开通查询接口
     * 根据工号查询 work_license_lx，将结果与用户输入的条件进行匹配：
     * - multiSkillPosition 为空：usercode + current_position 精确匹配
     * - multiSkillPosition 不为空：usercode + current_position 精确匹配 + certified_position1 模糊匹配
     */
    @PostMapping("/query")
    public ResponseEntity<Map<String, Object>> queryWorkStation(
            @RequestParam String usercode,
            @RequestParam String mingxiZuoye,
            @RequestParam String zhengshiGangwei,
            @RequestParam(required = false, defaultValue = "") String operatorCode,
            @RequestParam(required = false, defaultValue = "") String isMainOperator,
            @RequestParam(required = false, defaultValue = "") String multiSkillPosition) {

        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<Map<String, Object>> records = xxlJobMapper.queryWorkLicenseByUsercode(usercode.trim());

            String positionKey       = multiSkillPosition.trim();
            String gangweiKey        = zhengshiGangwei.trim();
            boolean filterByGangwei  = !gangweiKey.isEmpty();
            boolean filterByMultiSkill = !positionKey.isEmpty();

            List<Map<String, Object>> matched = new ArrayList<>();
            for (Map<String, Object> row : records) {
                String dbUsercode = toString(row.get("usercode"));
                if (!usercode.trim().equals(dbUsercode)) continue;

                // 正式岗位：填了才过滤
                if (filterByGangwei) {
                    String dbPosition = toString(row.get("current_position"));
                    if (!gangweiKey.equals(dbPosition)) continue;
                }

                // 多能工岗位：填了才模糊过滤（忽略大小写）
                if (filterByMultiSkill) {
                    String dbCertified = toString(row.get("certified_position1"));
                    if (!dbCertified.toLowerCase().contains(positionKey.toLowerCase())) continue;
                }

                matched.add(row);
            }

            if (!matched.isEmpty()) {
                result.put("status", "success");
                result.put("matched", true);
                result.put("data", matched);
            } else {
                result.put("status", "success");
                result.put("matched", false);
                result.put("message", "该用户：" + usercode
                        + (filterByGangwei    ? "，正式岗位：" + gangweiKey  : "")
                        + (filterByMultiSkill ? "，多能工岗位：" + positionKey : "")
                        + "，未找到匹配记录");
            }
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "查询失败：" + e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    /** 查询部门列表：YZAL001=部门编码（提交值），YZAL002=部门名称（显示值） */
    @GetMapping("/departments")
    public ResponseEntity<Map<String, Object>> getDepartments() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<Map<String, Object>> rows = mesdataJdbcTemplate.queryForList(
                    "SELECT YZAL001, YZAL002 FROM MESDATA.YZAL_F WHERE YZALENT=10 AND YZALSITE='SY' ORDER BY YZAL001");
            result.put("status", "success");
            result.put("data", rows);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "查询部门失败：" + e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    /** 查询 work_license_lx 表的所有字段名，用于前端展示 */
    @GetMapping("/columns")
    public ResponseEntity<Map<String, Object>> getColumns() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<Map<String, Object>> rows = xxlJobMapper.describeWorkLicense();
            List<String> columns = new ArrayList<>();
            for (Map<String, Object> row : rows) {
                Object field = row.get("Field");
                if (field != null) columns.add(field.toString());
            }
            result.put("status", "success");
            result.put("columns", columns);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    private String toString(Object val) {
        return val == null ? "" : val.toString().trim();
    }
}