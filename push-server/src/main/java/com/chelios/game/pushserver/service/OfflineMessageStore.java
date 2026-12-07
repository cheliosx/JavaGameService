package com.chelios.game.pushserver.service;

import com.chelios.game.common.config.GamePushProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 离线消息暂存。仅私聊/邮件类定向消息入队，全局广播不落离线。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OfflineMessageStore {

    private final StringRedisTemplate redisTemplate;
    private final GamePushProperties properties;

    public void save(long userId, @NonNull String messageJson) {
        String key = key(userId);
        try {
            redisTemplate.opsForList().rightPush(key, messageJson);
            redisTemplate.opsForList().trim(key, -properties.getOfflineMaxSize(), -1);
            redisTemplate.expire(key, properties.getOfflineTtl().toMillis(),
                    TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.warn("离线消息暂存失败, userId={}", userId, e);
        }
    }

    public List<String> drain(long userId) {
        String key = key(userId);
        try {
            List<String> messages = redisTemplate.opsForList().range(key, 0, -1);
            redisTemplate.delete(key);
            return messages == null ? List.of() : messages;
        } catch (Exception e) {
            log.warn("离线消息读取失败, userId={}", userId, e);
            return List.of();
        }
    }

    private @NonNull String key(long userId) {
        return properties.getOfflineKeyPrefix() + userId;
    }
}
