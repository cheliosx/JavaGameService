package com.chelios.game.common.cache;

import com.chelios.game.common.redis.RedisKeys;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 管理后台修改账号/角色后广播，登录服、游戏服收到后清理本地 Caffeine 缓存，
 * 避免 7 天缓存导致封禁、改名等操作不能及时生效。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CacheEvictPublisher {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public void evictAccount(long accountId) {
        publish(new CacheEvictMessage(CacheEvictMessage.TYPE_ACCOUNT, accountId));
    }

    public void evictRole(long roleId) {
        publish(new CacheEvictMessage(CacheEvictMessage.TYPE_ROLE, roleId));
    }

    private void publish(CacheEvictMessage message) {
        try {
            redisTemplate.convertAndSend(RedisKeys.CACHE_EVICT_CHANNEL,
                    Objects.requireNonNull(objectMapper.writeValueAsString(message)));
        } catch (Exception e) {
            log.warn("缓存失效广播失败: {}", message, e);
        }
    }
}
