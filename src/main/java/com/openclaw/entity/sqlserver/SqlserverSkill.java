package com.openclaw.entity.sqlserver;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SqlserverSkill {
    private Long id;
    private String name;
    private String description;
    private LocalDateTime createTime;
}
