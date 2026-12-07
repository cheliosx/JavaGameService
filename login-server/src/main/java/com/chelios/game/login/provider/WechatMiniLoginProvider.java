package com.chelios.game.login.provider;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.channel.Channel;
import com.chelios.game.login.config.LoginProperties;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * 微信小游戏登录：code 换取 openid。
 * 文档：https://developers.weixin.qq.com/minigame/dev/api-backend/open-api/login/auth.code2Session.html
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WechatMiniLoginProvider implements ThirdPartyLoginProvider {

    private static final String URL = "https://api.weixin.qq.com/sns/jscode2session";

    private final LoginProperties properties;
    private final RestClient restClient;

    @Override
    public Channel channel() {
        return Channel.WECHAT_MINI;
    }

    @Override
    public ThirdPartyUser login(ThirdPartyLoginRequest request) {
        String code = request.code() == null ? "" : request.code().trim();
        if (code.isEmpty()) {
            throw new BizException(ErrorCode.PARAM_INVALID, "缺少微信登录 code");
        }
        LoginProperties.Wechat config = properties.getWechat();
        if (properties.isMockEnabled() && code.startsWith("mock_")) {
            return new ThirdPartyUser(code, null,
                    request.nickname() == null || request.nickname().isBlank() ? "微信玩家" : request.nickname(),
                    request.avatar() == null ? "" : request.avatar());
        }
        if (config.getAppId().isBlank() || config.getSecret().isBlank()) {
            throw new BizException(ErrorCode.CHANNEL_NOT_SUPPORTED, "微信登录未配置 appId/secret");
        }

        String uri = UriComponentsBuilder.fromHttpUrl(URL)
                .queryParam("appid", config.getAppId())
                .queryParam("secret", config.getSecret())
                .queryParam("js_code", code)
                .queryParam("grant_type", "authorization_code")
                .encode()
                .toUriString();
        try {
            JsonNode body = restClient.get().uri(uri).retrieve().body(JsonNode.class);
            if (body == null) {
                throw new BizException(ErrorCode.THIRD_PARTY_LOGIN_FAILED);
            }
            int errCode = body.path("errcode").asInt(0);
            if (errCode != 0) {
                log.warn("微信登录失败: errcode={}, errmsg={}", errCode, body.path("errmsg").asText());
                throw new BizException(ErrorCode.THIRD_PARTY_LOGIN_FAILED, "微信登录失败: " + body.path("errmsg").asText());
            }
            String openId = body.path("openid").asText("");
            if (openId.isBlank()) {
                throw new BizException(ErrorCode.THIRD_PARTY_LOGIN_FAILED);
            }
            String unionId = body.path("unionid").asText("");
            String nickname = request.nickname() == null || request.nickname().isBlank() ? "微信玩家" : request.nickname();
            return new ThirdPartyUser(openId, unionId.isBlank() ? null : unionId, nickname,
                    request.avatar() == null ? "" : request.avatar());
        } catch (RestClientException e) {
            log.error("调用微信登录接口异常", e);
            throw new BizException(ErrorCode.THIRD_PARTY_LOGIN_FAILED, "微信登录服务暂不可用");
        }
    }
}
