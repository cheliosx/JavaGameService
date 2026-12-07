package com.chelios.game.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * 后台管理服务启动类，负责 Spring Boot 初始化、静态资源托管与运营后台组件装配。
 */
@SpringBootApplication(scanBasePackages = "com.chelios.game")
@MapperScan("com.chelios.game.common.mapper")
@ConfigurationPropertiesScan({"com.chelios.game.common.config", "com.chelios.game.admin.config"})
public class AdminServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdminServerApplication.class, args);
    }
}
