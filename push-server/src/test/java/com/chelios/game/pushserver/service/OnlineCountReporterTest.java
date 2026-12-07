package com.chelios.game.pushserver.service;

import com.chelios.game.common.redis.RedisKeys;
import com.chelios.game.pushserver.netty.ConnectionRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 在线人数上报单元测试，覆盖数值写入与 Redis 异常容错。
 */
@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class OnlineCountReporterTest {

    @Mock
    private ConnectionRegistry registry;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private OnlineCountReporter reporter;

    @Test
    void reportShouldWriteOnlineCountWithTtl() {
        when(registry.onlineUsers()).thenReturn(3);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        reporter.report();

        verify(valueOperations).set(RedisKeys.PUSH_ONLINE_COUNT, "3", 30, TimeUnit.SECONDS);
    }

    @Test
    void redisFailureShouldNotBreakScheduler() {
        when(registry.onlineUsers()).thenReturn(3);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doThrow(new IllegalStateException("redis down"))
                .when(valueOperations).set(anyString(), anyString(), eq(30L), eq(TimeUnit.SECONDS));

        assertDoesNotThrow(() -> reporter.report());
    }
}
