package com.openclaw.mapper.mysql;

import com.openclaw.entity.mysql.AbcRyGangWei;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AbcRyGangWeiMapper {
    List<AbcRyGangWei> findAll();
    int insert(AbcRyGangWei record);
    int updateById(AbcRyGangWei record);
    int deleteById(@Param("xuhao") Integer xuhao);
    int deleteByIds(@Param("list") List<Integer> ids);
    int batchInsert(@Param("list") List<AbcRyGangWei> list);
}
