package com.chelios.game.pushserver.service;

import com.chelios.game.common.config.GamePushProperties;
import com.chelios.game.common.push.PushToken;
import com.chelios.game.common.push.PushTokenStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

/**
 * 推送连接鉴权服务单元测试，覆盖令牌委托校验与配置透传。
 */
@ExtendWith(MockitoExtension.class)
class PushTokenServiceTest {

    @Mock
    private PushTokenStore pushTokenStore;

    private PushTokenService pushTokenService;

    @BeforeEach
    void setUp() {
        GamePushProperties properties = new GamePushProperties();
        properties.setTokenKeyPrefix("push:token:");
        pushTokenService = new PushTokenService(pushTokenStore, properties);
    }

    @Test
    void verifyShouldDelegateToStore() {
        PushToken token = new PushToken("t", 1L, 2L, 3L, "nick", System.currentTimeMillis() + 60_000);
        when(pushTokenStore.get("t")).thenReturn(Optional.of(token));

        assertTrue(pushTokenService.verify("t").isPresent());
        assertEquals(1L, pushTokenService.verify("t").orElseThrow().accountId());
    }

    @Test
    void missingTokenShouldBeEmpty() {
        when(pushTokenStore.get("missing")).thenReturn(Optional.empty());
        assertTrue(pushTokenService.verify("missing").isEmpty());
    }

    @Test
    void keyPrefixShouldComeFromProperties() {
        assertEquals("push:token:", pushTokenService.keyPrefix());
    }
}
