package com.chelios.game.login.service;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.channel.Channel;
import com.chelios.game.login.config.LoginProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 登录失败限流单元测试，覆盖阈值判断、首次失败设置过期、成功清理与脏数据容错。
 */
@ExtendWith(MockitoExtension.class)
class LoginAttemptGuardTest {

    private static final String KEY = "login:fail:password:player";

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private LoginAttemptGuard guard;

    @BeforeEach
    void setUp() {
        LoginProperties properties = new LoginProperties();
        properties.setMaxFailCount(2);
        properties.setFailWindow(Duration.ofMinutes(10));
        guard = new LoginAttemptGuard(redisTemplate, properties);
    }

    @Test
    void countBelowThresholdShouldPass() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(KEY)).thenReturn("1");

        assertDoesNotThrow(() -> guard.check(Channel.PASSWORD, "player"));
    }

    @Test
    void countAtThresholdShouldBeRejected() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(KEY)).thenReturn("2");

        BizException error = assertThrows(BizException.class,
                () -> guard.check(Channel.PASSWORD, "PLAYER"));
        assertEquals(ErrorCode.LOGIN_RATE_LIMITED, error.getErrorCode());
    }

    @Test
    void malformedCountShouldBeIgnored() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(KEY)).thenReturn("not-a-number");

        assertDoesNotThrow(() -> guard.check(Channel.PASSWORD, "player"));
    }

    @Test
    void firstFailureShouldSetExpiryWindow() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.increment(KEY)).thenReturn(1L);

        guard.onFailure(Channel.PASSWORD, "player");

        verify(redisTemplate).expire(KEY, 600_000, TimeUnit.MILLISECONDS);
    }

    @Test
    void subsequentFailureShouldNotResetExpiry() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.increment(KEY)).thenReturn(2L);

        guard.onFailure(Channel.PASSWORD, "player");

        verify(redisTemplate, never()).expire(KEY, 600_000, TimeUnit.MILLISECONDS);
    }

    @Test
    void successShouldClearCounter() {
        guard.onSuccess(Channel.PASSWORD, "player");

        verify(redisTemplate).delete(KEY);
    }
}
