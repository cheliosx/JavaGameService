package com.chelios.game.login.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * 登录服业务配置。第三方渠道的 appId/secret 通过环境变量注入，避免入库。
 */
@Data
@ConfigurationProperties(prefix = "game.login")
public class LoginProperties {

    /**
     * 本地联调开关：开启后 code 以 mock_ 开头可直接登录，生产必须关闭。
     */
    private boolean mockEnabled = false;

    private int maxFailCount = 10;

    private Duration failWindow = Duration.ofMinutes(10);

    private Wechat wechat = new Wechat();

    private Douyin douyin = new Douyin();

    private Google google = new Google();

    private Apple apple = new Apple();

    @Data
    public static class Wechat {
        private String appId = "";
        private String secret = "";
    }

    @Data
    public static class Douyin {
        private String appId = "";
        private String secret = "";
    }

    @Data
    public static class Google {
        private String clientId = "";
    }

    @Data
    public static class Apple {
        private String bundleId = "";
    }
}
