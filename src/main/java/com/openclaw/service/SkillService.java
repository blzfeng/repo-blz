package com.openclaw.service;

import com.openclaw.entity.mysql.MysqlSkill;
import com.openclaw.entity.oracle.OracleSkill;
import com.openclaw.entity.sqlserver.DataAnalysisSkill;
import com.openclaw.entity.sqlserver.DingQueryStock;
import com.openclaw.entity.sqlserver.SqlserverSkill;
import com.openclaw.mapper.oracle.OracleSkillMapper;
import com.openclaw.mapper.sqlserver.SqlserverSkillMapper;
import com.openclaw.mapper.xxljob.XxlJobMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SkillService {

    @Autowired
    private OracleSkillMapper oracleSkillMapper;

    @Autowired
    private SqlserverSkillMapper sqlserverSkillMapper;

    @Autowired
    private XxlJobMapper xxlJobMapper;

    public Map<String, Object> getMySQLData() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            // TEST1 表位于 xxl_job 数据库，使用 xxljob 数据源
            List<MysqlSkill> data = xxlJobMapper.findAll();
            result.put("status", "success");
            result.put("count", data.size());
            result.put("data", data);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "MySQL(xxl_job) query failed: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> getOracleData() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<OracleSkill> data = oracleSkillMapper.findAll();
            result.put("status", "success");
            result.put("count", data.size());
            result.put("data", data);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "Oracle query failed: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> getSqlServerData() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<SqlserverSkill> data = sqlserverSkillMapper.findAll();
            result.put("status", "success");
            result.put("count", data.size());
            result.put("data", data);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "SQL Server query failed: " + e.getMessage());
        }
        return result;
    }

    public Map<String, Object> getAllData() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("mysql", getMySQLData());
        result.put("oracle", getOracleData());
        result.put("sqlserver", getSqlServerData());
        return result;
    }

    /*正式接口编写*/
    public Map<Object, Object> Data_Analysis_Table() {
        Map<Object, Object> result = new LinkedHashMap<>();
        try {
            List<DataAnalysisSkill> data = sqlserverSkillMapper.Data_Analysis_Table();
            result.put("status", "success");
            result.put("count", data.size());
            result.put("data", data);
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "SQL Server query failed: " + e.getMessage());
        }
        return result;
    }

    public Map<Object, Object> queryWuLiaoInfo(String matCode, String matName) {
        Map<Object, Object> result = new LinkedHashMap<>();
        try {
            if ((matCode == null || matCode.isEmpty()) && (matName == null || matName.isEmpty())) {
                result.put("status", "error");
                result.put("message", "matcode 和 matname 不能同时为空");
                return result;
            }
            List<DingQueryStock> data_code = sqlserverSkillMapper.queryWuLiaoCode(matCode, matName);
            List<DingQueryStock> data_all = new ArrayList<>();
            if (data_code == null || data_code.isEmpty()) {
                result.put("status", "success");
                result.put("count", data_all.size());
                result.put("data", data_all);
                return result;
            }else{
                for (DingQueryStock item : data_code) {
                    String code = item.getMatCode();
                    if (code != null) {
                        List<DingQueryStock> data_2 = sqlserverSkillMapper.query1808Stock(code);
                        data_all.addAll(data_2);
                    }
                }
                result.put("status", "success");
                result.put("count", data_all.size());
                result.put("data", data_all);
            }

        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "SQL Server query failed: " + e.getMessage());
        }
        return result;
    }


}
