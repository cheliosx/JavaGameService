package com.chelios.game.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * 后台管理服务启动入口，负责 Spring Boot 初始化、静态资源托管与运营后台组件装配。
 *
 * <p>未完成初始化时切换到独立的 setup 应用，只提供配置向导接口；完成并重启后进入完整后台。</p>
 */
@SpringBootApplication(scanBasePackages = "com.chelios.game")
@MapperScan("com.chelios.game.common.mapper")
@ConfigurationPropertiesScan({"com.chelios.game.common.config", "com.chelios.game.admin.config"})
public class AdminServerApplication {

    public static void main(String[] args) {
        if (!com.chelios.setup.BootstrapFiles.initialized()) {
            SpringApplication setup = new SpringApplication(com.chelios.setup.AdminSetupApplication.class);
            setup.setAdditionalProfiles("setup");
            setup.run(args);
            return;
        }
        SpringApplication.run(AdminServerApplication.class, args);
    }
}
