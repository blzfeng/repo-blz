package com.openclaw.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class MesService {

    @Autowired
    @Qualifier("mesJdbcTemplate")
    private JdbcTemplate mesJdbcTemplate;

    public Map<String, Object> getCpeixunFugailv() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<Map<String, Object>> data = mesJdbcTemplate.queryForList(
                    "SELECT * FROM CPEIXUNFUGAILV");
            result.put("status", "success");
            result.put("count", data.size());
            result.put("data", data);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }
}
