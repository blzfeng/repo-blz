package com.openclaw.entity.mysql;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QyColConfig {
    private String configKey;
    private String configValue;
    private String updateTime;
}
