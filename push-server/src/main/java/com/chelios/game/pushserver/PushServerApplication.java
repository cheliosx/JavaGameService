package com.chelios.game.pushserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 推送服只扫描必需包，避免引入依赖数据库的公共组件（邮件、Mapper 等）。
 */
@SpringBootApplication(scanBasePackages = {
        "com.chelios.game.pushserver",
        "com.chelios.game.common.push",
        "com.chelios.game.common.config",
        "com.chelios.game.common.redis",
        "com.chelios.game.common.api"
})
@ConfigurationPropertiesScan("com.chelios.game.common.config")
@EnableScheduling
public class PushServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(PushServerApplication.class, args);
    }
}
