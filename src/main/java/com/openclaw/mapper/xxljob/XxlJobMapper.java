package com.openclaw.mapper.xxljob;

import com.openclaw.entity.mysql.MysqlSkill;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface XxlJobMapper {
    List<MysqlSkill> findAll();

    List<Map<String, Object>> queryWorkLicenseByUsercode(@Param("usercode") String usercode);

    List<Map<String, Object>> describeWorkLicense();
}
