package com.openclaw.service;

import com.openclaw.entity.mysql.QyColConfig;
import com.openclaw.entity.mysql.QyFactoryItem;
import com.openclaw.entity.mysql.QyProjectKpi;
import com.openclaw.mapper.mysql.QyColConfigMapper;
import com.openclaw.mapper.mysql.QyErChangMapper;
import com.openclaw.mapper.mysql.QyLvXiangMapper;
import com.openclaw.mapper.mysql.QyProjectKpiMapper;
import com.openclaw.mapper.mysql.QySanChangMapper;
import com.openclaw.mapper.mysql.QyYiChangMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class QuanyuanService {

    @Autowired
    private QyColConfigMapper colConfigMapper;

    @Autowired
    private QyProjectKpiMapper projectKpiMapper;

    @Autowired
    private QyYiChangMapper yiChangMapper;

    @Autowired
    private QyErChangMapper erChangMapper;

    @Autowired
    private QySanChangMapper sanChangMapper;

    @Autowired
    private QyLvXiangMapper lvXiangMapper;

    // ==================== 列标题配置 ====================

    public Map<String, Object> getColConfig() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            Map<String, String> config = new LinkedHashMap<>();
            colConfigMapper.findAll().forEach(c -> config.put(c.getConfigKey(), c.getConfigValue()));
            result.put("status", "success");
            result.put("data", config);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> saveColConfig(String configKey, String configValue) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            colConfigMapper.upsert(configKey, configValue);
            result.put("status", "success");
            result.put("message", "保存成功");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "保存失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 项目指标达成现状 ====================

    public Map<String, Object> getAllProjectKpi() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<QyProjectKpi> data = projectKpiMapper.findAll();
            result.put("status", "success");
            result.put("count", data.size());
            result.put("data", data);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> addProjectKpi(QyProjectKpi record) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int rows = projectKpiMapper.insert(record);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "新增成功" : "新增失败");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "新增失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> updateProjectKpi(Integer id, QyProjectKpi record) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            record.setId(id);
            int rows = projectKpiMapper.updateById(record);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "修改成功" : "记录不存在");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "修改失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> deleteProjectKpi(Integer id) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int rows = projectKpiMapper.deleteById(id);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "删除成功" : "记录不存在");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> batchDeleteProjectKpi(List<Integer> ids) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            if (ids == null || ids.isEmpty()) {
                result.put("status", "error");
                result.put("message", "请选择要删除的记录");
                return result;
            }
            int rows = projectKpiMapper.deleteByIds(ids);
            result.put("status", "success");
            result.put("message", "成功删除 " + rows + " 条记录");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "批量删除失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 通用工厂表操作 ====================

    private Map<String, Object> getAllFactory(List<QyFactoryItem> data) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "success");
        result.put("count", data.size());
        result.put("data", data);
        return result;
    }

    private Map<String, Object> insertFactory(int rows) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", rows > 0 ? "success" : "error");
        result.put("message", rows > 0 ? "新增成功" : "新增失败");
        return result;
    }

    private Map<String, Object> updateFactory(int rows) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", rows > 0 ? "success" : "error");
        result.put("message", rows > 0 ? "修改成功" : "记录不存在");
        return result;
    }

    private Map<String, Object> deleteFactory(int rows) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", rows > 0 ? "success" : "error");
        result.put("message", rows > 0 ? "删除成功" : "记录不存在");
        return result;
    }

    private Map<String, Object> batchDeleteFactory(int rows) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "success");
        result.put("message", "成功删除 " + rows + " 条记录");
        return result;
    }

    private Map<String, Object> errorResult(String msg, Exception e) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "error");
        result.put("message", msg + e.getMessage());
        return result;
    }

    // ==================== 一厂 ====================

    public Map<String, Object> getAllYiChang() {
        try {
            return getAllFactory(yiChangMapper.findAll());
        } catch (Exception e) {
            return errorResult("查询失败: ", e);
        }
    }

    public Map<String, Object> addYiChang(QyFactoryItem record) {
        try {
            return insertFactory(yiChangMapper.insert(record));
        } catch (Exception e) {
            return errorResult("新增失败: ", e);
        }
    }

    public Map<String, Object> updateYiChang(Integer id, QyFactoryItem record) {
        try {
            record.setId(id);
            return updateFactory(yiChangMapper.updateById(record));
        } catch (Exception e) {
            return errorResult("修改失败: ", e);
        }
    }

    public Map<String, Object> deleteYiChang(Integer id) {
        try {
            return deleteFactory(yiChangMapper.deleteById(id));
        } catch (Exception e) {
            return errorResult("删除失败: ", e);
        }
    }

    public Map<String, Object> batchDeleteYiChang(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("status", "error");
            r.put("message", "请选择要删除的记录");
            return r;
        }
        try {
            return batchDeleteFactory(yiChangMapper.deleteByIds(ids));
        } catch (Exception e) {
            return errorResult("批量删除失败: ", e);
        }
    }

    // ==================== 二厂 ====================

    public Map<String, Object> getAllErChang() {
        try {
            return getAllFactory(erChangMapper.findAll());
        } catch (Exception e) {
            return errorResult("查询失败: ", e);
        }
    }

    public Map<String, Object> addErChang(QyFactoryItem record) {
        try {
            return insertFactory(erChangMapper.insert(record));
        } catch (Exception e) {
            return errorResult("新增失败: ", e);
        }
    }

    public Map<String, Object> updateErChang(Integer id, QyFactoryItem record) {
        try {
            record.setId(id);
            return updateFactory(erChangMapper.updateById(record));
        } catch (Exception e) {
            return errorResult("修改失败: ", e);
        }
    }

    public Map<String, Object> deleteErChang(Integer id) {
        try {
            return deleteFactory(erChangMapper.deleteById(id));
        } catch (Exception e) {
            return errorResult("删除失败: ", e);
        }
    }

    public Map<String, Object> batchDeleteErChang(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("status", "error");
            r.put("message", "请选择要删除的记录");
            return r;
        }
        try {
            return batchDeleteFactory(erChangMapper.deleteByIds(ids));
        } catch (Exception e) {
            return errorResult("批量删除失败: ", e);
        }
    }

    // ==================== 三厂 ====================

    public Map<String, Object> getAllSanChang() {
        try {
            return getAllFactory(sanChangMapper.findAll());
        } catch (Exception e) {
            return errorResult("查询失败: ", e);
        }
    }

    public Map<String, Object> addSanChang(QyFactoryItem record) {
        try {
            return insertFactory(sanChangMapper.insert(record));
        } catch (Exception e) {
            return errorResult("新增失败: ", e);
        }
    }

    public Map<String, Object> updateSanChang(Integer id, QyFactoryItem record) {
        try {
            record.setId(id);
            return updateFactory(sanChangMapper.updateById(record));
        } catch (Exception e) {
            return errorResult("修改失败: ", e);
        }
    }

    public Map<String, Object> deleteSanChang(Integer id) {
        try {
            return deleteFactory(sanChangMapper.deleteById(id));
        } catch (Exception e) {
            return errorResult("删除失败: ", e);
        }
    }

    public Map<String, Object> batchDeleteSanChang(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("status", "error");
            r.put("message", "请选择要删除的记录");
            return r;
        }
        try {
            return batchDeleteFactory(sanChangMapper.deleteByIds(ids));
        } catch (Exception e) {
            return errorResult("批量删除失败: ", e);
        }
    }

    // ==================== 绿享 ====================

    public Map<String, Object> getAllLvXiang() {
        try {
            return getAllFactory(lvXiangMapper.findAll());
        } catch (Exception e) {
            return errorResult("查询失败: ", e);
        }
    }

    public Map<String, Object> addLvXiang(QyFactoryItem record) {
        try {
            return insertFactory(lvXiangMapper.insert(record));
        } catch (Exception e) {
            return errorResult("新增失败: ", e);
        }
    }

    public Map<String, Object> updateLvXiang(Integer id, QyFactoryItem record) {
        try {
            record.setId(id);
            return updateFactory(lvXiangMapper.updateById(record));
        } catch (Exception e) {
            return errorResult("修改失败: ", e);
        }
    }

    public Map<String, Object> deleteLvXiang(Integer id) {
        try {
            return deleteFactory(lvXiangMapper.deleteById(id));
        } catch (Exception e) {
            return errorResult("删除失败: ", e);
        }
    }

    public Map<String, Object> batchDeleteLvXiang(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("status", "error");
            r.put("message", "请选择要删除的记录");
            return r;
        }
        try {
            return batchDeleteFactory(lvXiangMapper.deleteByIds(ids));
        } catch (Exception e) {
            return errorResult("批量删除失败: ", e);
        }
    }

    // ==================== 提交（更新UPTIME） ====================

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Map<String, Object> buildSubmitResult(int rows) {
        Map<String, Object> result = new LinkedHashMap<>();
        String now = LocalDateTime.now().format(DT_FMT);
        result.put("status", "success");
        result.put("message", "提交成功，共更新 " + rows + " 条记录，更新时间：" + now);
        result.put("uptime", now);
        return result;
    }

    public Map<String, Object> submitYiChang() {
        try {
            return buildSubmitResult(yiChangMapper.submitAll());
        } catch (Exception e) {
            return errorResult("提交失败: ", e);
        }
    }

    public Map<String, Object> submitErChang() {
        try {
            return buildSubmitResult(erChangMapper.submitAll());
        } catch (Exception e) {
            return errorResult("提交失败: ", e);
        }
    }

    public Map<String, Object> submitSanChang() {
        try {
            return buildSubmitResult(sanChangMapper.submitAll());
        } catch (Exception e) {
            return errorResult("提交失败: ", e);
        }
    }

    public Map<String, Object> submitLvXiang() {
        try {
            return buildSubmitResult(lvXiangMapper.submitAll());
        } catch (Exception e) {
            return errorResult("提交失败: ", e);
        }
    }
}
