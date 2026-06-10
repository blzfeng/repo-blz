package com.openclaw.mapper.mysql;

import com.openclaw.entity.mysql.MysqlSkill;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MysqlSkillMapper {
    List<MysqlSkill> findAll();
}
