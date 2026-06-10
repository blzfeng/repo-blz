package com.openclaw.mapper.mysql;

import com.openclaw.entity.mysql.CjiaoLianZhiXing;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CjiaoLianZhiXingMapper {
    List<CjiaoLianZhiXing> findAll();
    int insert(CjiaoLianZhiXing record);
    int updateByXuhao(CjiaoLianZhiXing record);
    int deleteByXuhao(@Param("xuhao") Long xuhao);
    int deleteByXuhaos(@Param("list") List<Long> xuhaos);
    int batchInsert(@Param("list") List<CjiaoLianZhiXing> list);
}
