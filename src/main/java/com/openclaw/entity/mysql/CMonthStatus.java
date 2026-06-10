package com.openclaw.entity.mysql;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CMonthStatus {
    private Integer id;
    private String type;
    private String kpiname;
    private String quanzhong;
    private String yeardixian;
    private String yeardabiao;
    private String yeartiaozhan;
    private String monthdabiao;
    private String fmshiji;
    private String smshiji;
    private String sanshiji;
    private String forshiji;
    private String firshiji;
    private String sxitshiji;
    private String sevshiji;
    private String bashiji;
    private String jiushiji;
    private String tenshiji;
    private String shiyishiji;
    private String shiershiji;
    private String monthleiji;
    private String leijipiancha;
}
