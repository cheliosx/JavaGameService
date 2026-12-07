package com.chelios.game.login.provider;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.channel.Channel;
import com.chelios.game.login.config.LoginProperties;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 抖音小游戏登录：code 换取 openid。
 * 文档：https://developer.open-douyin.com/docs/resource/zh-CN/mini-game/develop/api/server-side/open-interface/code2session
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DouyinMiniLoginProvider implements ThirdPartyLoginProvider {

    private static final String URL = "https://developer.toutiao.com/api/apps/v2/jscode2session";

    private final LoginProperties properties;
    private final RestClient restClient;

    @Override
    public Channel channel() {
        return Channel.DOUYIN_MINI;
    }

    @Override
    public ThirdPartyUser login(ThirdPartyLoginRequest request) {
        String code = request.code() == null ? "" : request.code().trim();
        if (code.isEmpty()) {
            throw new BizException(ErrorCode.PARAM_INVALID, "缺少抖音登录 code");
        }
        LoginProperties.Douyin config = properties.getDouyin();
        if (properties.isMockEnabled() && code.startsWith("mock_")) {
            return new ThirdPartyUser(code, null,
                    request.nickname() == null || request.nickname().isBlank() ? "抖音玩家" : request.nickname(),
                    request.avatar() == null ? "" : request.avatar());
        }
        if (config.getAppId().isBlank() || config.getSecret().isBlank()) {
            throw new BizException(ErrorCode.CHANNEL_NOT_SUPPORTED, "抖音登录未配置 appId/secret");
        }

        Map<String, String> payload = new HashMap<>();
        payload.put("appid", config.getAppId());
        payload.put("secret", config.getSecret());
        payload.put("code", code);
        payload.put("anonymous_code", request.anonymousCode() == null ? "" : request.anonymousCode());
        try {
            JsonNode body = restClient.post()
                    .uri(URL)
                    .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                    .body(payload)
                    .retrieve()
                    .body(JsonNode.class);
            if (body == null) {
                throw new BizException(ErrorCode.THIRD_PARTY_LOGIN_FAILED);
            }
            int errNo = body.path("err_no").asInt(-1);
            if (errNo != 0) {
                log.warn("抖音登录失败: err_no={}, err_tips={}", errNo, body.path("err_tips").asText());
                throw new BizException(ErrorCode.THIRD_PARTY_LOGIN_FAILED,
                        "抖音登录失败: " + body.path("err_tips").asText());
            }
            JsonNode data = body.path("data");
            String openId = data.path("openid").asText("");
            if (openId.isBlank()) {
                throw new BizException(ErrorCode.THIRD_PARTY_LOGIN_FAILED);
            }
            String unionId = data.path("unionid").asText("");
            String nickname = request.nickname() == null || request.nickname().isBlank() ? "抖音玩家" : request.nickname();
            return new ThirdPartyUser(openId, unionId.isBlank() ? null : unionId, nickname,
                    request.avatar() == null ? "" : request.avatar());
        } catch (RestClientException e) {
            log.error("调用抖音登录接口异常", e);
            throw new BizException(ErrorCode.THIRD_PARTY_LOGIN_FAILED, "抖音登录服务暂不可用");
        }
    }
}
