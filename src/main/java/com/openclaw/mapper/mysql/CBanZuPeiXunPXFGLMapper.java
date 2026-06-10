package com.openclaw.mapper.mysql;

import com.openclaw.entity.mysql.CBanZuPeiXunPXFGL;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CBanZuPeiXunPXFGLMapper {
    List<CBanZuPeiXunPXFGL> findAll();
    int insert(CBanZuPeiXunPXFGL record);
    int updateById(CBanZuPeiXunPXFGL record);
    int deleteById(@Param("id") Integer id);
    int deleteByIds(@Param("list") List<Integer> ids);
    int batchInsert(@Param("list") List<CBanZuPeiXunPXFGL> list);
}
