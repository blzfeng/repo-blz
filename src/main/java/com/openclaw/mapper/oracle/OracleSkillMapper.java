package com.openclaw.mapper.oracle;

import com.openclaw.entity.oracle.OracleSkill;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OracleSkillMapper {
    List<OracleSkill> findAll();
}
