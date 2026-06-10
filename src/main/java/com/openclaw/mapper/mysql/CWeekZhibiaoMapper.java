package com.openclaw.mapper.mysql;

import com.openclaw.entity.mysql.CWeekZhibiao;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CWeekZhibiaoMapper {
    List<CWeekZhibiao> findAll();
    int insert(CWeekZhibiao record);
    int updateById(CWeekZhibiao record);
    int deleteById(@Param("xuhao") Integer xuhao);
}
