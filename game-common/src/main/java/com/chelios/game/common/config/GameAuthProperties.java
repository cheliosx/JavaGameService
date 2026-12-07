package com.chelios.game.common.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * 登录态与请求签名配置，定义访问凭证、防重放随机串及本地缓存有效期。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "game.auth")
public class GameAuthProperties {

    /** accessId / secret 的有效期。 */
    private Duration tokenTtl = Duration.ofDays(7);

    /** 允许的客户端时间误差。 */
    private Duration clockSkew = Duration.ofMinutes(5);

    /** 请求随机串保存时长，用于防重放。 */
    private Duration nonceTtl = Duration.ofMinutes(10);

    /**
     * 登录态在进程内的缓存时长。Redis 才是权威数据源，
     * 本地只做短缓存，保证多实例下 refresh / 注销能快速生效。
     */
    private Duration localCacheTtl = Duration.ofMinutes(5);
}
