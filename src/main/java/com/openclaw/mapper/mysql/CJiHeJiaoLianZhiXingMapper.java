package com.openclaw.mapper.mysql;

import com.openclaw.entity.mysql.CJiHeJiaoLianZhiXing;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CJiHeJiaoLianZhiXingMapper {
    List<CJiHeJiaoLianZhiXing> findAll();
    int insert(CJiHeJiaoLianZhiXing record);
    int updateById(CJiHeJiaoLianZhiXing record);
    int deleteById(@Param("id") Long id);
    int deleteByIds(@Param("list") List<Long> ids);
    int batchInsert(@Param("list") List<CJiHeJiaoLianZhiXing> list);
}
