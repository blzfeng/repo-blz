package com.openclaw.mapper.sqlserver;

import com.openclaw.entity.sqlserver.InsertConsumableXxl;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface InsertConsumableXxlMapper {

    List<Map<String, Object>> getTableColumns();

    int insertData(InsertConsumableXxl entity);

    List<InsertConsumableXxl> queryByStcodeAndMatcode(@Param("stcode") String stcode,
                                                       @Param("matcode") String matcode);

    void callSpCreate1304Form(@Param("rowid") String rowid);

    void callSpCreate1105Form(@Param("rowid") String rowid);
}
