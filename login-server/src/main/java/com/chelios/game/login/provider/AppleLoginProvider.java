package com.chelios.game.login.provider;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.channel.Channel;
import com.chelios.game.login.config.LoginProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * iOS（Sign in with Apple）登录预留实现。
 * 正式接入时校验 identityToken（JWKS + bundleId/aud），使用 sub 作为 openId。
 */
@Component
@RequiredArgsConstructor
public class AppleLoginProvider implements ThirdPartyLoginProvider {

    private final LoginProperties properties;

    @Override
    public Channel channel() {
        return Channel.APPLE_IOS;
    }

    @Override
    public ThirdPartyUser login(ThirdPartyLoginRequest request) {
        String code = request.code() == null ? "" : request.code().trim();
        if (properties.isMockEnabled() && code.startsWith("mock_")) {
            return new ThirdPartyUser(code, null,
                    request.nickname() == null || request.nickname().isBlank() ? "iOS 玩家" : request.nickname(),
                    request.avatar() == null ? "" : request.avatar());
        }
        if (properties.getApple().getBundleId().isBlank()) {
            throw new BizException(ErrorCode.CHANNEL_NOT_SUPPORTED, "iOS 登录尚未开通");
        }
        throw new BizException(ErrorCode.CHANNEL_NOT_SUPPORTED, "iOS 登录校验逻辑待接入");
    }
}
