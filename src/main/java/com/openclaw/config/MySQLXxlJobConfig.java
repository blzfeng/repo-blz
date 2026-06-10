package com.openclaw.config;

import com.alibaba.druid.pool.DruidDataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import javax.sql.DataSource;

/**
 * MySQL xxl_job DataSource Configuration（第二个 MySQL 数据源）
 * Mapper 包：com.openclaw.mapper.xxljob
 * XML 路径：classpath:mapper/xxljob/*.xml
 */
@Configuration
@MapperScan(basePackages = "com.openclaw.mapper.xxljob", sqlSessionFactoryRef = "xxljobSqlSessionFactory")
public class MySQLXxlJobConfig {

    @Value("${spring.datasource.xxljob.url}")
    private String url;

    @Value("${spring.datasource.xxljob.username}")
    private String username;

    @Value("${spring.datasource.xxljob.password}")
    private String password;

    @Value("${spring.datasource.xxljob.driver-class-name}")
    private String driverClassName;

    @Bean(name = "xxljobDataSource")
    public DataSource xxljobDataSource() {
        DruidDataSource dataSource = new DruidDataSource();
        dataSource.setUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setDriverClassName(driverClassName);
        dataSource.setInitialSize(5);
        dataSource.setMinIdle(5);
        dataSource.setMaxActive(20);
        dataSource.setMaxWait(60000);
        dataSource.setValidationQuery("SELECT 1");
        dataSource.setTestWhileIdle(true);
        dataSource.setTestOnBorrow(false);
        dataSource.setTestOnReturn(false);
        return dataSource;
    }

    @Bean(name = "xxljobJdbcTemplate")
    public JdbcTemplate xxljobJdbcTemplate(
            @org.springframework.beans.factory.annotation.Qualifier("xxljobDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean(name = "xxljobTransactionManager")
    public DataSourceTransactionManager xxljobTransactionManager(
            @org.springframework.beans.factory.annotation.Qualifier("xxljobDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean(name = "xxljobSqlSessionFactory")
    public SqlSessionFactory xxljobSqlSessionFactory(
            @org.springframework.beans.factory.annotation.Qualifier("xxljobDataSource") DataSource dataSource) throws Exception {
        SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
        sessionFactory.setDataSource(dataSource);
        sessionFactory.setMapperLocations(new PathMatchingResourcePatternResolver()
                .getResources("classpath:mapper/xxljob/*.xml"));
        sessionFactory.setTypeAliasesPackage("com.openclaw.entity.xxljob");
        sessionFactory.getObject().getConfiguration().setMapUnderscoreToCamelCase(true);
        return sessionFactory.getObject();
    }
}
