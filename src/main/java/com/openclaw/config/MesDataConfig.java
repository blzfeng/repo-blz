package com.openclaw.config;

import com.alibaba.druid.pool.DruidDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import javax.sql.DataSource;

/**
 * MESDATA Oracle DataSource Configuration (172.16.5.114 / mesdata)
 */
@Configuration
public class MesDataConfig {

    @Value("${spring.datasource.mesdata.url}")
    private String url;

    @Value("${spring.datasource.mesdata.username}")
    private String username;

    @Value("${spring.datasource.mesdata.password}")
    private String password;

    @Value("${spring.datasource.mesdata.driver-class-name}")
    private String driverClassName;

    @Bean(name = "mesdataDataSource")
    public DataSource mesdataDataSource() {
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

    @Bean(name = "mesdataJdbcTemplate")
    public JdbcTemplate mesdataJdbcTemplate() {
        return new JdbcTemplate(mesdataDataSource());
    }

    @Bean(name = "mesdataTransactionManager")
    public DataSourceTransactionManager mesdataTransactionManager() {
        return new DataSourceTransactionManager(mesdataDataSource());
    }
}
