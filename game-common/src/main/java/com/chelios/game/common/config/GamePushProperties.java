package com.chelios.game.common.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * 推送相关配置（游戏服写入、推送服消费、客户端连接共用）。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "game.push")
public class GamePushProperties {

    /** Redis Stream 键。 */
    private String streamKey = "push:stream";

    /** 游戏服写入消息后通过 Pub/Sub 唤醒推送服。 */
    private String notifyChannel = "push:notify";

    /** 推送服消费组。 */
    private String consumerGroup = "push-server";

    /** Stream 最大保留条数。 */
    private long streamMaxLen = 100_000;

    /** WebSocket 连接令牌有效期。 */
    private Duration tokenTtl = Duration.ofHours(12);

    private String tokenKeyPrefix = "push:token:";

    private String offlineKeyPrefix = "push:offline:";

    private int offlineMaxSize = 200;

    private Duration offlineTtl = Duration.ofDays(7);

    /** 定时兜底拉取间隔（毫秒）。 */
    private long pollIntervalMs = 3_000;

    /** 客户端连接地址，登录角色时返回。 */
    private String wsUrl = "ws://127.0.0.1:8083/ws";

    /** Netty 监听端口。 */
    private int wsPort = 8083;

    private String wsPath = "/ws";

    /** 心跳空闲秒数，超时断开。 */
    private int heartbeatSeconds = 90;
}
