package com.chelios.game.login.service;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.channel.Channel;
import com.chelios.game.common.redis.RedisKeys;
import com.chelios.game.login.config.LoginProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 登录失败次数限制，防止撞库。计数存 Redis，过期即自动清零。
 */
@Component
@RequiredArgsConstructor
public class LoginAttemptGuard {

    private final StringRedisTemplate redisTemplate;
    private final LoginProperties properties;

    public void check(Channel channel, String identifier) {
        String value = redisTemplate.opsForValue().get(key(channel, identifier));
        if (value == null) {
            return;
        }
        long count;
        try {
            count = Long.parseLong(value);
        } catch (NumberFormatException e) {
            return;
        }
        if (count >= properties.getMaxFailCount()) {
            throw new BizException(ErrorCode.LOGIN_RATE_LIMITED);
        }
    }

    public void onFailure(Channel channel, String identifier) {
        String key = key(channel, identifier);
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            redisTemplate.expire(key, properties.getFailWindow().toMillis(), TimeUnit.MILLISECONDS);
        }
    }

    public void onSuccess(Channel channel, String identifier) {
        redisTemplate.delete(key(channel, identifier));
    }

    private @NonNull String key(Channel channel, String identifier) {
        return RedisKeys.loginFail(channel.getCode(), identifier == null ? "unknown" : identifier.toLowerCase());
    }
}
