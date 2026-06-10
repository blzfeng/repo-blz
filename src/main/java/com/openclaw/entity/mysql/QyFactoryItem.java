package com.openclaw.entity.mysql;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QyFactoryItem {
    private Integer id;
    private String kpiname;
    private String montharrive;
    private String firmubiao;
    private String firarrive;
    private String pianchaAna;
    private String jiangcheng;
    private String nextweekZhibiao;
    private String doplan;
    private String zerenren;
    private String finishtime;
    private String uptime;
}
