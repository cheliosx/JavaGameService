package com.chelios.game.pushserver.service;

import com.chelios.game.common.redis.RedisKeys;
import com.chelios.game.pushserver.netty.ConnectionRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 在线人数写入 Redis，后台仪表盘读取；TTL 保证推送服宕机后快速归零。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OnlineCountReporter {

    private final ConnectionRegistry registry;
    private final StringRedisTemplate redisTemplate;

    @Scheduled(fixedDelay = 10_000, initialDelay = 5_000)
    public void report() {
        int online = registry.onlineUsers();
        try {
            redisTemplate.opsForValue().set(RedisKeys.PUSH_ONLINE_COUNT,
                    Objects.requireNonNull(String.valueOf(online)),
                    30, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.debug("在线人数上报失败: {}", e.getMessage());
        }
    }
}
