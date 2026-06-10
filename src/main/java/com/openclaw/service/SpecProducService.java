package com.openclaw.service;

import com.openclaw.entity.mysql.CMonthStatus;
import com.openclaw.entity.mysql.CWeekZhibiao;
import com.openclaw.mapper.mysql.CMonthStatusMapper;
import com.openclaw.mapper.mysql.CWeekZhibiaoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SpecProducService {

    @Autowired
    private CWeekZhibiaoMapper weekZhibiaoMapper;

    @Autowired
    private CMonthStatusMapper monthStatusMapper;

    // ==================== 周度指标达成表 ====================

    public Map<String, Object> getAllWeekZhibiao() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<CWeekZhibiao> data = weekZhibiaoMapper.findAll();
            result.put("status", "success");
            result.put("count", data.size());
            result.put("data", data);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> addWeekZhibiao(CWeekZhibiao record) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int rows = weekZhibiaoMapper.insert(record);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "新增成功" : "新增失败");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "新增失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> updateWeekZhibiao(Integer xuhao, CWeekZhibiao record) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            record.setXuhao(xuhao);
            int rows = weekZhibiaoMapper.updateById(record);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "修改成功" : "记录不存在");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "修改失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> deleteWeekZhibiao(Integer xuhao) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int rows = weekZhibiaoMapper.deleteById(xuhao);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "删除成功" : "记录不存在");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 1-12月现状表 ====================

    public Map<String, Object> getAllMonthStatus() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<CMonthStatus> data = monthStatusMapper.findAll();
            result.put("status", "success");
            result.put("count", data.size());
            result.put("data", data);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> addMonthStatus(CMonthStatus record) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int rows = monthStatusMapper.insert(record);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "新增成功" : "新增失败");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "新增失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> updateMonthStatus(Integer id, CMonthStatus record) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            record.setId(id);
            int rows = monthStatusMapper.updateById(record);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "修改成功" : "记录不存在");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "修改失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> deleteMonthStatus(Integer id) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int rows = monthStatusMapper.deleteById(id);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "删除成功" : "记录不存在");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }
}
