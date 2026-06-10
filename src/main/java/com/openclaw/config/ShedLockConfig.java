package com.openclaw.config;

import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.provider.jdbctemplate.JdbcTemplateLockProvider;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * ShedLock 分布式调度锁配置。
 *
 * 作用：保证同一定时任务在多实例并发时只有一个实例执行，解决重复写入问题。
 * 锁状态持久化到 MySQL（shedlock 表），复用已有的 mysqlJdbcTemplate。
 */
@Configuration
@EnableSchedulerLock(defaultLockAtMostFor = "PT2H")
public class ShedLockConfig {

    /**
     * 使用 MySQL（jp_lake）存储锁状态，复用现有数据源，不引入新依赖。
     * usingDbTime()：用数据库时间做锁超时判断，避免各节点服务器时钟偏差导致的问题。
     */
    @Bean
    public LockProvider lockProvider(@Qualifier("mysqlJdbcTemplate") JdbcTemplate jdbcTemplate) {
        return new JdbcTemplateLockProvider(
                JdbcTemplateLockProvider.Configuration.builder()
                        .withJdbcTemplate(jdbcTemplate)
                        .usingDbTime()
                        .build()
        );
    }
}