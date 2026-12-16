package com.chelios.game.admin.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 服务健康监控配置，由初始化向导写入 bootstrap.yml。
 */
@Data
@ConfigurationProperties(prefix = "game.admin.control")
public class AdminControlProperties {

    private Service login = new Service("登录服", "http://127.0.0.1:8081/api/meta/health");

    private Service game = new Service("游戏服", "http://127.0.0.1:8082/api/game/health");

    private Service push = new Service("推送服", "http://127.0.0.1:8093/actuator/health");

    private Monitor monitor = new Monitor();

    @Data
    public static class Service {
        private String title;
        private String healthUrl;

        public Service() {
        }

        public Service(String title, String healthUrl) {
            this.title = title;
            this.healthUrl = healthUrl;
        }
    }

    @Data
    public static class Monitor {
        private long intervalMs = 15_000;
        private int timeoutMs = 3_000;
        private int failureThreshold = 2;
        private Email email = new Email();
    }

    @Data
    public static class Email {
        private boolean enabled;
        private String host;
        private int port = 465;
        private String username;
        private String password;
        private String from;
        private String encryption = "SSL";
        private List<String> to = new ArrayList<>();
    }
}
