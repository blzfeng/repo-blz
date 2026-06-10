package com.openclaw;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Spring Boot Application - Multi DataSource Project
 *
 * Note: We exclude DataSourceAutoConfiguration because we manually configure multiple datasources
 */
@EnableAsync
@EnableScheduling
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class OpenclawApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenclawApplication.class, args);
        System.out.println("===========================================");
        System.out.println("  openclaw_skill_All 项目已启动!");
        System.out.println("  后端测试接口: GET http://localhost:8097/api/test");
        System.out.println("  后端测试交付预警接口: GET http://localhost:8097/api/data_analysis/sqlserver");
        System.out.println("  后端测试物料库存接口: GET http://localhost:8097/api/querywuliaoinfo?matname=夜宴灰");
        System.out.println("  前端测试培训执行、稽核执行和班组长覆盖-ABC多能工信息接口-相: GET http://localhost:8097/training.html");
        System.out.println("  前端测试全员培训目标等信息接口-相: GET http://localhost:8097/quanyuan.html");
        System.out.println("  前端测试1-12月现状和周目标等信息接口-谷磊: GET http://localhost:8097/specproduc.html");
        System.out.println("===========================================");
    }
}
