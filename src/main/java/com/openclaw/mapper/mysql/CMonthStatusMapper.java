package com.openclaw.mapper.mysql;

import com.openclaw.entity.mysql.CMonthStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CMonthStatusMapper {
    List<CMonthStatus> findAll();
    int insert(CMonthStatus record);
    int updateById(CMonthStatus record);
    int deleteById(@Param("id") Integer id);
}
