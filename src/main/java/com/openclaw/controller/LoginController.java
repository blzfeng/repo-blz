package com.openclaw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 登录认证接口
 * 权限规则：
 *   202503050021、2021109335 → quanyuan, training
 *   2019029072              → tiaojizhujishou
 */
@RestController
@RequestMapping("/api/auth")
public class LoginController {

    @Autowired
    @Qualifier("mysqlJdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    /** 页面权限配置 */
    private static final Map<String, List<String>> PAGE_PERMISSIONS = new LinkedHashMap<>();

    static {
        PAGE_PERMISSIONS.put("202603020026", Arrays.asList("quanyuan", "training", "tiaojizhujishou"));
        PAGE_PERMISSIONS.put("202503050021", Arrays.asList("quanyuan", "training"));
        PAGE_PERMISSIONS.put("2021109335",   Arrays.asList("quanyuan", "training"));
        PAGE_PERMISSIONS.put("202506250012", Arrays.asList("quanyuan", "training"));
        PAGE_PERMISSIONS.put("2019029072",   Arrays.asList("tiaojizhujishou"));
    }

    /** 登录 */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body, HttpSession session) {
        Map<String, Object> result = new LinkedHashMap<>();
        String gonghao  = body.get("gonghao");
        String password = body.get("password");

        if (gonghao == null || gonghao.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            result.put("status", "error");
            result.put("message", "工号和密码不能为空");
            return result;
        }

        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT * FROM c_login_user WHERE gonghao = ? AND password = ?",
                gonghao.trim(), password.trim()
            );
            if (rows.isEmpty()) {
                result.put("status", "error");
                result.put("message", "工号或密码错误");
                return result;
            }

            List<String> pages = PAGE_PERMISSIONS.getOrDefault(gonghao.trim(), Collections.emptyList());
            session.setAttribute("loginGonghao", gonghao.trim());
            session.setAttribute("allowedPages",  pages);

            result.put("status",       "success");
            result.put("message",      "登录成功");
            result.put("gonghao",      gonghao.trim());
            result.put("allowedPages", pages);
        } catch (Exception e) {
            result.put("status",  "error");
            result.put("message", "登录失败：" + e.getMessage());
        }
        return result;
    }

    /** 登出 */
    @PostMapping("/logout")
    public Map<String, Object> logout(HttpSession session) {
        session.invalidate();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status",  "success");
        result.put("message", "已退出登录");
        return result;
    }

    /** 查询当前登录用户信息 */
    @GetMapping("/me")
    public Map<String, Object> me(HttpSession session) {
        Map<String, Object> result = new LinkedHashMap<>();
        String gonghao = (String) session.getAttribute("loginGonghao");
        if (gonghao == null) {
            result.put("status",  "error");
            result.put("message", "未登录");
            return result;
        }
        @SuppressWarnings("unchecked")
        List<String> pages = (List<String>) session.getAttribute("allowedPages");
        result.put("status",       "success");
        result.put("gonghao",      gonghao);
        result.put("allowedPages", pages);
        return result;
    }
}
