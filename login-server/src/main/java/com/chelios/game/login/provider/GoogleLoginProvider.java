package com.chelios.game.login.provider;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.channel.Channel;
import com.chelios.game.login.config.LoginProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Google 登录预留实现。
 * 正式接入时在此校验 Google ID Token（建议使用 google-api-client 或 Nimbus 校验 JWKS 签名与 aud），
 * 校验通过后返回 sub 作为 openId。当前配置为空时返回明确的未开通提示。
 */
@Component
@RequiredArgsConstructor
public class GoogleLoginProvider implements ThirdPartyLoginProvider {

    private final LoginProperties properties;

    @Override
    public Channel channel() {
        return Channel.GOOGLE;
    }

    @Override
    public ThirdPartyUser login(ThirdPartyLoginRequest request) {
        String code = request.code() == null ? "" : request.code().trim();
        if (properties.isMockEnabled() && code.startsWith("mock_")) {
            return new ThirdPartyUser(code, null,
                    request.nickname() == null || request.nickname().isBlank() ? "Google 玩家" : request.nickname(),
                    request.avatar() == null ? "" : request.avatar());
        }
        if (properties.getGoogle().getClientId().isBlank()) {
            throw new BizException(ErrorCode.CHANNEL_NOT_SUPPORTED, "Google 登录尚未开通");
        }
        // TODO 校验 idToken 的签名、aud、iss 与过期时间，成功后使用 sub 作为 openId。
        throw new BizException(ErrorCode.CHANNEL_NOT_SUPPORTED, "Google 登录校验逻辑待接入");
    }
}
