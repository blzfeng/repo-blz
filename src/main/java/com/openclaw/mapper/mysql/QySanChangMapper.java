package com.openclaw.mapper.mysql;

import com.openclaw.entity.mysql.QyFactoryItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface QySanChangMapper {
    List<QyFactoryItem> findAll();
    int insert(QyFactoryItem record);
    int updateById(QyFactoryItem record);
    int deleteById(@Param("id") Integer id);
    int deleteByIds(@Param("list") List<Integer> ids);
    int submitAll();
}
