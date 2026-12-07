package com.chelios.game.login;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * 登录服启动类，负责 Spring Boot 初始化、Flyway 数据库迁移与组件扫描。
 */
@SpringBootApplication(scanBasePackages = "com.chelios.game")
@MapperScan("com.chelios.game.common.mapper")
@ConfigurationPropertiesScan({"com.chelios.game.common.config", "com.chelios.game.login.config"})
public class LoginServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(LoginServerApplication.class, args);
    }
}
