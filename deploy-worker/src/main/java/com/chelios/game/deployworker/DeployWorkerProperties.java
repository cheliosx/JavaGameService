package com.chelios.game.deployworker;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 发布执行器配置。SSH 私钥不进入数据库，只保存文件名，实际文件放在 worker 的密钥目录。
 */
@Data
@ConfigurationProperties(prefix = "game.deploy.worker")
public class DeployWorkerProperties {

    private boolean enabled = true;

    private long pollIntervalMs = 5000;

    private String ansibleCommand = "ansible-playbook";

    private String playbook = "deploy/ansible/deploy-service.yml";

    private String sshKeyDir = "./keys";

    private String knownHostsFile = "";

    private String serviceUnitPrefix = "chelios-";

    private int timeoutSeconds = 900;

    private String logDir = "logs/deploy";

    private String workerId = "";
}
