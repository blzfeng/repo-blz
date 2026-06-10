package com.openclaw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 调机主机手 CRUD 接口（动态读取 czhujishou 表结构）
 */
@RestController
@RequestMapping("/api/zhujishou")
public class ZhuJiShouController {

    private static final String TABLE = "czhujishou";

    @Autowired
    @Qualifier("mysqlJdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    /** 获取表的列信息（含主键标识） */
    @GetMapping("/schema")
    public Map<String, Object> schema() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            String db = jdbcTemplate.queryForObject("SELECT DATABASE()", String.class);
            List<Map<String, Object>> cols = jdbcTemplate.queryForList(
                "SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_KEY, COLUMN_COMMENT " +
                "FROM information_schema.COLUMNS " +
                "WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? " +
                "ORDER BY ORDINAL_POSITION",
                db, TABLE
            );
            result.put("status",  "success");
            result.put("columns", cols);
            result.put("primaryKey", cols.stream()
                .filter(c -> "PRI".equals(c.get("COLUMN_KEY")))
                .map(c -> c.get("COLUMN_NAME").toString())
                .findFirst().orElse("id"));
        } catch (Exception e) {
            result.put("status",  "error");
            result.put("message", "获取表结构失败：" + e.getMessage());
        }
        return result;
    }

    /** 查询所有记录 */
    @GetMapping
    public Map<String, Object> findAll() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT * FROM `" + TABLE + "` ORDER BY 1"
            );
            result.put("status", "success");
            result.put("count",  rows.size());
            result.put("data",   rows);
        } catch (Exception e) {
            result.put("status",  "error");
            result.put("message", "查询失败：" + e.getMessage());
        }
        return result;
    }

    /** 新增记录 */
    @PostMapping
    public Map<String, Object> add(@RequestBody Map<String, Object> body, HttpSession session) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (!hasPermission(session)) {
            result.put("status",  "error");
            result.put("message", "无操作权限，请先登录或联系管理员");
            return result;
        }
        try {
            String pk = getPrimaryKey();
            Map<String, Object> data = filterBody(body, pk);
            if (data.isEmpty()) {
                result.put("status",  "error");
                result.put("message", "请提供至少一个字段");
                return result;
            }
            String cols   = data.keySet().stream().map(k -> "`" + k + "`").collect(Collectors.joining(", "));
            String params = data.keySet().stream().map(k -> "?").collect(Collectors.joining(", "));
            int rows = jdbcTemplate.update(
                "INSERT INTO `" + TABLE + "` (" + cols + ") VALUES (" + params + ")",
                data.values().toArray()
            );
            result.put("status",  rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "新增成功" : "新增失败");
        } catch (Exception e) {
            result.put("status",  "error");
            result.put("message", "新增失败：" + e.getMessage());
        }
        return result;
    }

    /** 修改记录（按主键） */
    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable("id") String id,
                                      @RequestBody Map<String, Object> body,
                                      HttpSession session) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (!hasPermission(session)) {
            result.put("status",  "error");
            result.put("message", "无操作权限，请先登录或联系管理员");
            return result;
        }
        try {
            String pk   = getPrimaryKey();
            Map<String, Object> data = filterBody(body, pk);
            if (data.isEmpty()) {
                result.put("status",  "error");
                result.put("message", "没有可修改的字段");
                return result;
            }
            String setClause = data.keySet().stream()
                .map(k -> "`" + k + "` = ?")
                .collect(Collectors.joining(", "));
            List<Object> params = new ArrayList<>(data.values());
            params.add(id);
            int rows = jdbcTemplate.update(
                "UPDATE `" + TABLE + "` SET " + setClause + " WHERE `" + pk + "` = ?",
                params.toArray()
            );
            result.put("status",  rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "修改成功" : "记录不存在");
        } catch (Exception e) {
            result.put("status",  "error");
            result.put("message", "修改失败：" + e.getMessage());
        }
        return result;
    }

    /** 删除记录（按主键） */
    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable("id") String id, HttpSession session) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (!hasPermission(session)) {
            result.put("status",  "error");
            result.put("message", "无操作权限，请先登录或联系管理员");
            return result;
        }
        try {
            String pk   = getPrimaryKey();
            int rows = jdbcTemplate.update(
                "DELETE FROM `" + TABLE + "` WHERE `" + pk + "` = ?", id
            );
            result.put("status",  rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "删除成功" : "记录不存在");
        } catch (Exception e) {
            result.put("status",  "error");
            result.put("message", "删除失败：" + e.getMessage());
        }
        return result;
    }

    /** 批量删除 */
    @DeleteMapping("/batch")
    public Map<String, Object> batchDelete(@RequestBody List<String> ids, HttpSession session) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (!hasPermission(session)) {
            result.put("status",  "error");
            result.put("message", "无操作权限，请先登录或联系管理员");
            return result;
        }
        if (ids == null || ids.isEmpty()) {
            result.put("status",  "error");
            result.put("message", "请选择要删除的记录");
            return result;
        }
        try {
            String pk = getPrimaryKey();
            String holders = ids.stream().map(i -> "?").collect(Collectors.joining(", "));
            int rows = jdbcTemplate.update(
                "DELETE FROM `" + TABLE + "` WHERE `" + pk + "` IN (" + holders + ")",
                ids.toArray()
            );
            result.put("status",  "success");
            result.put("message", "成功删除 " + rows + " 条记录");
        } catch (Exception e) {
            result.put("status",  "error");
            result.put("message", "批量删除失败：" + e.getMessage());
        }
        return result;
    }

    private String getPrimaryKey() {
        String db = jdbcTemplate.queryForObject("SELECT DATABASE()", String.class);
        List<Map<String, Object>> cols = jdbcTemplate.queryForList(
            "SELECT COLUMN_NAME FROM information_schema.COLUMNS " +
            "WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? AND COLUMN_KEY = 'PRI' LIMIT 1",
            db, TABLE
        );
        return cols.isEmpty() ? "id" : cols.get(0).get("COLUMN_NAME").toString();
    }

    private Map<String, Object> filterBody(Map<String, Object> body, String pk) {
        Map<String, Object> data = new LinkedHashMap<>();
        body.forEach((k, v) -> {
            if (!k.equalsIgnoreCase(pk) && v != null && !v.toString().trim().isEmpty()) {
                data.put(k, v);
            }
        });
        return data;
    }

    private boolean hasPermission(HttpSession session) {
        @SuppressWarnings("unchecked")
        List<String> pages = (List<String>) session.getAttribute("allowedPages");
        return pages != null && pages.contains("tiaojizhujishou");
    }
}
