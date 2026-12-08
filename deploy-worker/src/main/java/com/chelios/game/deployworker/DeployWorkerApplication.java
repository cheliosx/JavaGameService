package com.chelios.game.deployworker;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 独立发布执行器：轮询 t_deploy_job，调用 Ansible 完成 jar 发布。
 */
@SpringBootApplication(scanBasePackages = "com.chelios.game.deployworker")
@MapperScan("com.chelios.game.common.mapper")
@ConfigurationPropertiesScan("com.chelios.game.deployworker")
@EnableScheduling
public class DeployWorkerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeployWorkerApplication.class, args);
    }
}
