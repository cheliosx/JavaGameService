package com.chelios.game.gameserver;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * 游戏服启动类，负责 Spring Boot 初始化与游戏领域组件装配。
 */
@SpringBootApplication(scanBasePackages = "com.chelios.game")
@MapperScan("com.chelios.game.common.mapper")
@ConfigurationPropertiesScan({"com.chelios.game.common.config", "com.chelios.game.gameserver.config"})
public class GameServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(GameServerApplication.class, args);
    }
}
