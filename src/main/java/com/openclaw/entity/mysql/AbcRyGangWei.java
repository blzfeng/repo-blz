package com.openclaw.entity.mysql;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ABCRYGANGWEI 岗位管理表
 * 序号|备注|工号|姓名|部门|课室|班组|正式岗位|岗位级别|正式A|正式B|正式C|正式多能工|实习A|实习B|实习C|实习多能工
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AbcRyGangWei {
    private Integer xuhao;           // 序号（自增主键）
    private String beizhu;           // 备注
    private String gonghao;          // 工号
    private String xingming;         // 姓名
    private String bumen;            // 部门
    private String keshi;            // 课室
    private String banzu;            // 班组
    private String zhengshigangwei;  // 正式岗位
    private String gangweijibei;     // 岗位级别
    private String zhengshuia;       // 正式A
    private String zhengshuib;       // 正式B
    private String zhengshuic;       // 正式C
    private String zhengshiduonengong; // 正式多能工
    private String shixia;           // 实习A
    private String shixib;           // 实习B
    private String shixic;           // 实习C
    private String shixiduonengong;  // 实习多能工
}
