package com.chelios.game.common.push;

import com.chelios.game.common.config.GamePushProperties;
import com.chelios.game.common.security.HmacSigner;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 推送连接令牌：游戏服签发，推送服校验。与 accessId/secret 分离，
 * 只授予"建立 WebSocket 连接"的能力，泄露后影响面更小。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PushTokenStore {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final GamePushProperties properties;

    public String issue(long accountId, long roleId, long serverId, String nickname) {
        String token = HmacSigner.randomToken();
        long now = System.currentTimeMillis();
        PushToken pushToken = new PushToken(token, accountId, roleId, serverId, nickname,
                now + properties.getTokenTtl().toMillis());
        try {
            redisTemplate.opsForValue().set(
                    key(token),
                    Objects.requireNonNull(objectMapper.writeValueAsString(pushToken)),
                    properties.getTokenTtl().toMillis(), TimeUnit.MILLISECONDS);
            return token;
        } catch (Exception e) {
            throw new IllegalStateException("签发推送令牌失败", e);
        }
    }

    public Optional<PushToken> get(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        String json = redisTemplate.opsForValue().get(key(token));
        if (json == null) {
            return Optional.empty();
        }
        try {
            PushToken pushToken = objectMapper.readValue(json, PushToken.class);
            if (pushToken.expired(System.currentTimeMillis())) {
                revoke(token);
                return Optional.empty();
            }
            return Optional.of(pushToken);
        } catch (Exception e) {
            log.warn("推送令牌解析失败: {}", e.getMessage());
            return Optional.empty();
        }
    }

    public void revoke(String token) {
        if (token != null && !token.isBlank()) {
            redisTemplate.delete(key(token));
        }
    }

    private @NonNull String key(String token) {
        return properties.getTokenKeyPrefix() + token;
    }
}
