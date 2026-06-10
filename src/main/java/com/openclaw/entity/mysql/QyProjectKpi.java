package com.openclaw.entity.mysql;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QyProjectKpi {
    private Integer id;
    private String kpiname;
    private String montharrive;
    private String firzhou;
    private String seczhou;
    private String sanzhou;
    private String sizhou;
    private String wuzhou;
    private String weekmubiao;
    private String monthleiji;
    private String nextweekmubiao;
    private String defen;
}
