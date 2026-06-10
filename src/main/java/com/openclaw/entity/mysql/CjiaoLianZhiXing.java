package com.openclaw.entity.mysql;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CjiaoLianZhiXing {
    private Long xuhao;
    private Integer id;
    private String zhiji;
    private String name;
    private String gonghao;
    private String bumn;
    private String keshi;
    private String banzu;
    private String gangwei;
    private Integer mubiao;
}
