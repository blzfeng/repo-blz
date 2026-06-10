package com.openclaw.mapper.mysql;

import com.openclaw.entity.mysql.QyColConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface QyColConfigMapper {
    List<QyColConfig> findAll();
    int upsert(@Param("configKey") String configKey, @Param("configValue") String configValue);
}
