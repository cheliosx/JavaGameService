package com.chelios.setup;

import java.util.List;

/**
 * 初始化向导提交的数据。所有嵌套配置同时用于连接测试和写入 bootstrap.yml。
 */
public record SetupRequest(
        AdminAccount admin,
        MysqlConfig mysql,
        RedisConfig redis,
        EmailConfig email,
        ServiceConfig services) {

    public record AdminAccount(String username, String password, String realName) {
    }

    public record MysqlConfig(String host, Integer port, String database,
                              String username, String password) {
    }

    public record RedisConfig(String host, Integer port, String password, Integer database) {
    }

    /**
     * encryption: SSL / STARTTLS / NONE。
     */
    public record EmailConfig(boolean enabled, String host, Integer port, String username,
                              String password, String from, List<String> to, String encryption) {
    }

    public record ServiceConfig(String javaCommand, String workDir, String loginJar,
                                String gameJar, String pushJar) {
    }
}
