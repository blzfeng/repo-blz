package com.openclaw.config;

import com.alibaba.druid.pool.DruidDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import javax.sql.DataSource;

/**
 * MES Oracle DataSource Configuration (172.16.5.114 / mesdemo)
 */
@Configuration
public class MesConfig {

    @Value("${spring.datasource.mysql.mes.url}")
    private String url;

    @Value("${spring.datasource.mysql.mes.username}")
    private String username;

    @Value("${spring.datasource.mysql.mes.password}")
    private String password;

    @Value("${spring.datasource.mysql.mes.driver-class-name}")
    private String driverClassName;

    @Bean(name = "mesDataSource")
    public DataSource mesDataSource() {
        DruidDataSource ds = new DruidDataSource();
        ds.setUrl(url);
        ds.setUsername(username);
        ds.setPassword(password);
        ds.setDriverClassName(driverClassName);
        ds.setInitialSize(3);
        ds.setMinIdle(3);
        ds.setMaxActive(10);
        ds.setMaxWait(60000);
        ds.setValidationQuery("SELECT 1 FROM DUAL");
        ds.setTestWhileIdle(true);
        ds.setTestOnBorrow(false);
        ds.setTestOnReturn(false);
        return ds;
    }

    @Bean(name = "mesJdbcTemplate")
    public JdbcTemplate mesJdbcTemplate() {
        return new JdbcTemplate(mesDataSource());
    }

    @Bean(name = "mesTransactionManager")
    public DataSourceTransactionManager mesTransactionManager() {
        return new DataSourceTransactionManager(mesDataSource());
    }
}
