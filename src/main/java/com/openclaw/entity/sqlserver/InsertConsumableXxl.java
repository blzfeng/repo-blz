package com.openclaw.entity.sqlserver;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InsertConsumableXxl {
    private String uniqueCodeAnzhuang;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date docDate;
    private String rowid;
    private String callintypename;
    private String docType;
    private String stcode;
    private String stname;
    private String hdMemo;
    private String matcode;
    private Double digit;
}
