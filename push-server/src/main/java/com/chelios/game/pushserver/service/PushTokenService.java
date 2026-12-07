package com.chelios.game.pushserver.service;

import com.chelios.game.common.config.GamePushProperties;
import com.chelios.game.common.push.PushToken;
import com.chelios.game.common.push.PushTokenStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 推送连接鉴权：校验游戏服签发的短期令牌。
 */
@Service
@RequiredArgsConstructor
public class PushTokenService {

    private final PushTokenStore pushTokenStore;
    private final GamePushProperties properties;

    public Optional<PushToken> verify(String token) {
        return pushTokenStore.get(token);
    }

    public String keyPrefix() {
        return properties.getTokenKeyPrefix();
    }
}
