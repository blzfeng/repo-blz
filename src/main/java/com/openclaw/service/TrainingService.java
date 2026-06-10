package com.openclaw.service;

import com.openclaw.entity.mysql.AbcRyGangWei;
import com.openclaw.entity.mysql.CBanZuPeiXunPXFGL;
import com.openclaw.entity.mysql.CJiHeJiaoLianZhiXing;
import com.openclaw.entity.mysql.CjiaoLianZhiXing;
import com.openclaw.mapper.mysql.AbcRyGangWeiMapper;
import com.openclaw.mapper.mysql.CBanZuPeiXunPXFGLMapper;
import com.openclaw.mapper.mysql.CJiHeJiaoLianZhiXingMapper;
import com.openclaw.mapper.mysql.CjiaoLianZhiXingMapper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TrainingService {

    @Autowired
    private CjiaoLianZhiXingMapper jiaolianMapper;

    @Autowired
    private CJiHeJiaoLianZhiXingMapper jiheMapper;

    @Autowired
    private CBanZuPeiXunPXFGLMapper banzuMapper;

    @Autowired
    private AbcRyGangWeiMapper abcRyGangWeiMapper;

    // ==================== 一对一培训教练执行 ====================

    public Map<String, Object> getAllJiaoLian() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<CjiaoLianZhiXing> data = jiaolianMapper.findAll();
            result.put("status", "success");
            result.put("count", data.size());
            result.put("data", data);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> addJiaoLian(CjiaoLianZhiXing record) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int rows = jiaolianMapper.insert(record);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "新增成功" : "新增失败");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "新增失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> updateJiaoLan(Long xuhao, CjiaoLianZhiXing record) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            record.setXuhao(xuhao);
            int rows = jiaolianMapper.updateByXuhao(record);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "修改成功" : "记录不存在");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "修改失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> deleteJiaoLian(Long xuhao) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int rows = jiaolianMapper.deleteByXuhao(xuhao);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "删除成功" : "记录不存在");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> batchDeleteJiaoLian(List<Long> xuhaos) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            if (xuhaos == null || xuhaos.isEmpty()) {
                result.put("status", "error");
                result.put("message", "请选择要删除的记录");
                return result;
            }
            int rows = jiaolianMapper.deleteByXuhaos(xuhaos);
            result.put("status", "success");
            result.put("message", "成功删除 " + rows + " 条记录");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "批量删除失败: " + e.getMessage());
        }
        return result;
    }

    /** Excel 导入 — 表1
     * 列顺序：ID序号 | ZHIJI职级 | NAME姓名 | GONGHAO工号 | BUMN部门 | KESHI课室 | BANZU班组 | GANGWEI岗位 | MUBIAO月目标人数
     */
    public Map<String, Object> importJiaoLianFromExcel(MultipartFile file) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<CjiaoLianZhiXing> list = new ArrayList<>();
            Workbook wb = openWorkbook(file);
            Sheet sheet = wb.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {  // 跳过第1行表头
                Row row = sheet.getRow(i);
                if (row == null || isRowBlank(row)) continue;
                CjiaoLianZhiXing r = new CjiaoLianZhiXing();
                r.setId(toInt(row, 0));
                r.setZhiji(toStr(row, 1));
                r.setName(toStr(row, 2));
                r.setGonghao(toStr(row, 3));
                r.setBumn(toStr(row, 4));
                r.setKeshi(toStr(row, 5));
                r.setBanzu(toStr(row, 6));
                r.setGangwei(toStr(row, 7));
                r.setMubiao(toInt(row, 8));
                list.add(r);
            }
            wb.close();
            if (list.isEmpty()) {
                result.put("status", "error");
                result.put("message", "Excel 中无有效数据（请确认第1行为表头，从第2行开始填写数据）");
                return result;
            }
            int rows = jiaolianMapper.batchInsert(list);
            result.put("status", "success");
            result.put("message", "成功导入 " + rows + " 条记录");
            result.put("count", rows);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "导入失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 稽核教练执行 ====================

    public Map<String, Object> getAllJiHe() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<CJiHeJiaoLianZhiXing> data = jiheMapper.findAll();
            result.put("status", "success");
            result.put("count", data.size());
            result.put("data", data);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> addJiHe(CJiHeJiaoLianZhiXing record) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int rows = jiheMapper.insert(record);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "新增成功" : "新增失败");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "新增失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> updateJiHe(Long id, CJiHeJiaoLianZhiXing record) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            record.setId(id);
            int rows = jiheMapper.updateById(record);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "修改成功" : "记录不存在");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "修改失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> deleteJiHe(Long id) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int rows = jiheMapper.deleteById(id);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "删除成功" : "记录不存在");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> batchDeleteJiHe(List<Long> ids) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            if (ids == null || ids.isEmpty()) {
                result.put("status", "error");
                result.put("message", "请选择要删除的记录");
                return result;
            }
            int rows = jiheMapper.deleteByIds(ids);
            result.put("status", "success");
            result.put("message", "成功删除 " + rows + " 条记录");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "批量删除失败: " + e.getMessage());
        }
        return result;
    }

    /** Excel 导入 — 表2
     * 列顺序：ZHIJI职级 | NAME姓名 | GONGHAO工号 | BUMN部门 | KESHI课室 | BANZU班组 | GANGWEI岗位 | MUBIAO月目标人数
     */
    public Map<String, Object> importJiHeFromExcel(MultipartFile file) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<CJiHeJiaoLianZhiXing> list = new ArrayList<>();
            Workbook wb = openWorkbook(file);
            Sheet sheet = wb.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isRowBlank(row)) continue;
                CJiHeJiaoLianZhiXing r = new CJiHeJiaoLianZhiXing();
                r.setZhiji(toStr(row, 0));
                r.setName(toStr(row, 1));
                r.setGonghao(toStr(row, 2));
                r.setBumn(toStr(row, 3));
                r.setKeshi(toStr(row, 4));
                r.setBanzu(toStr(row, 5));
                r.setGangwei(toStr(row, 6));
                r.setMubiao(toInt(row, 7));
                list.add(r);
            }
            wb.close();
            if (list.isEmpty()) {
                result.put("status", "error");
                result.put("message", "Excel 中无有效数据（请确认第1行为表头，从第2行开始填写数据）");
                return result;
            }
            int rows = jiheMapper.batchInsert(list);
            result.put("status", "success");
            result.put("message", "成功导入 " + rows + " 条记录");
            result.put("count", rows);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "导入失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 班组培训PX付给管理 ====================

    public Map<String, Object> getAllBanZu() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<CBanZuPeiXunPXFGL> data = banzuMapper.findAll();
            result.put("status", "success");
            result.put("count", data.size());
            result.put("data", data);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> addBanZu(CBanZuPeiXunPXFGL record) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int rows = banzuMapper.insert(record);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "新增成功" : "新增失败");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "新增失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> updateBanZu(Integer id, CBanZuPeiXunPXFGL record) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            record.setId(id);
            int rows = banzuMapper.updateById(record);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "修改成功" : "记录不存在");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "修改失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> deleteBanZu(Integer id) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int rows = banzuMapper.deleteById(id);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "删除成功" : "记录不存在");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> batchDeleteBanZu(List<Integer> ids) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            if (ids == null || ids.isEmpty()) {
                result.put("status", "error");
                result.put("message", "请选择要删除的记录");
                return result;
            }
            int rows = banzuMapper.deleteByIds(ids);
            result.put("status", "success");
            result.put("message", "成功删除 " + rows + " 条记录");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "批量删除失败: " + e.getMessage());
        }
        return result;
    }

    /** Excel 导入 — 表3
     * 列顺序：RIQI日期 | MOKUAI模块 | BIANHAO编号 | NAME姓名 | GONGHAO工号 | BANZU班组 | KESHI课室 | BUMEN部门 | UPTIME更新时间
     */
    public Map<String, Object> importBanZuFromExcel(MultipartFile file) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<CBanZuPeiXunPXFGL> list = new ArrayList<>();
            Workbook wb = openWorkbook(file);
            Sheet sheet = wb.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isRowBlank(row)) continue;
                CBanZuPeiXunPXFGL r = new CBanZuPeiXunPXFGL();
                r.setRiqi(toStr(row, 0));
                r.setMokuai(toStr(row, 1));
                r.setBianhao(toStr(row, 2));
                r.setName(toStr(row, 3));
                r.setGonghao(toStr(row, 4));
                r.setBanzu(toStr(row, 5));
                r.setKeshi(toStr(row, 6));
                r.setBumen(toStr(row, 7));
                r.setUptime(toStr(row, 8));
                list.add(r);
            }
            wb.close();
            if (list.isEmpty()) {
                result.put("status", "error");
                result.put("message", "Excel 中无有效数据（请确认第1行为表头，从第2行开始填写数据）");
                return result;
            }
            int rows = banzuMapper.batchInsert(list);
            result.put("status", "success");
            result.put("message", "成功导入 " + rows + " 条记录");
            result.put("count", rows);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "导入失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 岗位管理 ABCRYGANGWEI ====================

    public Map<String, Object> getAllAbcRyGangWei() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<AbcRyGangWei> data = abcRyGangWeiMapper.findAll();
            result.put("status", "success");
            result.put("count", data.size());
            result.put("data", data);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> addAbcRyGangWei(AbcRyGangWei record) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int rows = abcRyGangWeiMapper.insert(record);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "新增成功" : "新增失败");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "新增失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> updateAbcRyGangWei(Integer xuhao, AbcRyGangWei record) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            record.setXuhao(xuhao);
            int rows = abcRyGangWeiMapper.updateById(record);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "修改成功" : "记录不存在");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "修改失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> deleteAbcRyGangWei(Integer xuhao) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            int rows = abcRyGangWeiMapper.deleteById(xuhao);
            result.put("status", rows > 0 ? "success" : "error");
            result.put("message", rows > 0 ? "删除成功" : "记录不存在");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> batchDeleteAbcRyGangWei(List<Integer> ids) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            if (ids == null || ids.isEmpty()) {
                result.put("status", "error");
                result.put("message", "请选择要删除的记录");
                return result;
            }
            int rows = abcRyGangWeiMapper.deleteByIds(ids);
            result.put("status", "success");
            result.put("message", "成功删除 " + rows + " 条记录");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "批量删除失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * Excel 导入 — 表4 ABCRYGANGWEI
     * 列顺序（第1行表头，第2行起数据）：
     * 序号(忽略) | 备注 | 工号 | 姓名 | 部门 | 课室 | 班组 | 正式岗位 | 岗位级别 |
     * 正式A | 正式B | 正式C | 正式多能工 | 实习A | 实习B | 实习C | 实习多能工
     */
    public Map<String, Object> importAbcRyGangWeiFromExcel(MultipartFile file) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<AbcRyGangWei> list = new ArrayList<>();
            Workbook wb = openWorkbook(file);
            Sheet sheet = wb.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isRowBlank(row)) continue;
                AbcRyGangWei r = new AbcRyGangWei();
                // col 0: 序号（自增，跳过）
                r.setBeizhu(toStr(row, 1));
                r.setGonghao(toStr(row, 2));
                r.setXingming(toStr(row, 3));
                r.setBumen(toStr(row, 4));
                r.setKeshi(toStr(row, 5));
                r.setBanzu(toStr(row, 6));
                r.setZhengshigangwei(toStr(row, 7));
                r.setGangweijibei(toStr(row, 8));
                r.setZhengshuia(toStr(row, 9));
                r.setZhengshuib(toStr(row, 10));
                r.setZhengshuic(toStr(row, 11));
                r.setZhengshiduonengong(toStr(row, 12));
                r.setShixia(toStr(row, 13));
                r.setShixib(toStr(row, 14));
                r.setShixic(toStr(row, 15));
                r.setShixiduonengong(toStr(row, 16));
                list.add(r);
            }
            wb.close();
            if (list.isEmpty()) {
                result.put("status", "error");
                result.put("message", "Excel 中无有效数据（请确认第1行为表头，从第2行开始填写数据）");
                return result;
            }
            int rows = abcRyGangWeiMapper.batchInsert(list);
            result.put("status", "success");
            result.put("message", "成功导入 " + rows + " 条记录");
            result.put("count", rows);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "导入失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== Excel 工具方法 ====================

    private Workbook openWorkbook(MultipartFile file) throws Exception {
        String name = file.getOriginalFilename();
        InputStream is = file.getInputStream();
        if (name != null && name.toLowerCase().endsWith(".xls")) {
            return new HSSFWorkbook(is);
        }
        return new XSSFWorkbook(is);
    }

    private String toStr(Row row, int col) {
        Cell cell = row.getCell(col);
        if (cell == null) return null;
        cell.setCellType(CellType.STRING);
        String v = cell.getStringCellValue().trim();
        return v.isEmpty() ? null : v;
    }

    private Integer toInt(Row row, int col) {
        Cell cell = row.getCell(col);
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC) {
            return (int) cell.getNumericCellValue();
        }
        cell.setCellType(CellType.STRING);
        String v = cell.getStringCellValue().trim();
        if (v.isEmpty()) return null;
        try { return Integer.parseInt(v); } catch (NumberFormatException e) { return null; }
    }

    private boolean isRowBlank(Row row) {
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String v = cell.toString().trim();
                if (!v.isEmpty()) return false;
            }
        }
        return true;
    }
}
