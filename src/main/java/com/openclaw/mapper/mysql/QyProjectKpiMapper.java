package com.openclaw.mapper.mysql;

import com.openclaw.entity.mysql.QyProjectKpi;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface QyProjectKpiMapper {
    List<QyProjectKpi> findAll();
    int insert(QyProjectKpi record);
    int updateById(QyProjectKpi record);
    int deleteById(@Param("id") Integer id);
    int deleteByIds(@Param("list") List<Integer> ids);
}
