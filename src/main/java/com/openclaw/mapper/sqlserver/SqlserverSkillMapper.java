package com.openclaw.mapper.sqlserver;

import com.openclaw.entity.sqlserver.DataAnalysisSkill;
import com.openclaw.entity.sqlserver.DingQueryStock;
import com.openclaw.entity.sqlserver.SqlserverSkill;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SqlserverSkillMapper {
    List<SqlserverSkill> findAll();

    List<DataAnalysisSkill> Data_Analysis_Table();

    List<DingQueryStock> queryWuLiaoCode(@Param("MatCode") String MatCode,@Param("matName") String matName);

    List<DingQueryStock> query1808Stock(@Param("MatCode") String MatCode);
}
