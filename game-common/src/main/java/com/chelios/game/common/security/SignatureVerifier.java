package com.chelios.game.common.security;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.config.GameAuthProperties;
import com.chelios.game.common.redis.RedisKeys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * 校验 X-Access-Id / X-Timestamp / X-Nonce / X-Sign 四个请求头。
 * 时间戳、防重放、HMAC 三重校验，任何一步失败都拒绝请求。
 */
@Component
@RequiredArgsConstructor
public class SignatureVerifier {

    public static final String HEADER_ACCESS_ID = "X-Access-Id";
    public static final String HEADER_TIMESTAMP = "X-Timestamp";
    public static final String HEADER_NONCE = "X-Nonce";
    public static final String HEADER_SIGN = "X-Sign";

    private final AccessTokenStore accessTokenStore;
    private final StringRedisTemplate redisTemplate;
    private final GameAuthProperties authProperties;

    public GamePrincipal verify(HttpServletRequest request) {
        String accessId = request.getHeader(HEADER_ACCESS_ID);
        String timestampText = request.getHeader(HEADER_TIMESTAMP);
        String nonce = request.getHeader(HEADER_NONCE);
        String sign = request.getHeader(HEADER_SIGN);

        if (isBlank(accessId) || isBlank(timestampText) || isBlank(nonce) || isBlank(sign)) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "缺少签名请求头");
        }
        long timestamp;
        try {
            timestamp = Long.parseLong(timestampText);
        } catch (NumberFormatException e) {
            throw new BizException(ErrorCode.SIGN_INVALID, "时间戳格式错误");
        }
        if (nonce.length() < 8 || nonce.length() > 64) {
            throw new BizException(ErrorCode.SIGN_INVALID, "随机串长度不合法");
        }
        long skew = Math.abs(System.currentTimeMillis() - timestamp);
        if (skew > authProperties.getClockSkew().toMillis()) {
            throw new BizException(ErrorCode.SIGN_EXPIRED);
        }

        AccessToken token = accessTokenStore.get(accessId)
                .orElseThrow(() -> new BizException(ErrorCode.TOKEN_EXPIRED));

        String pathWithQuery = request.getRequestURI();
        if (request.getQueryString() != null && !request.getQueryString().isBlank()) {
            pathWithQuery += "?" + request.getQueryString();
        }
        String canonical = HmacSigner.canonical(request.getMethod(), pathWithQuery, accessId, timestamp, nonce);
        if (!HmacSigner.verifyHex(token.secret(), canonical, sign)) {
            throw new BizException(ErrorCode.SIGN_INVALID);
        }

        String nonceKey = RedisKeys.authNonce(accessId, nonce);
        Duration nonceTtl = authProperties.getNonceTtl() == null
                ? Duration.ofMinutes(10) : authProperties.getNonceTtl();
        Boolean fresh = redisTemplate.opsForValue()
                .setIfAbsent(nonceKey, "1", nonceTtl.toMillis(), TimeUnit.MILLISECONDS);
        if (!Boolean.TRUE.equals(fresh)) {
            throw new BizException(ErrorCode.SIGN_REPLAYED);
        }

        return new GamePrincipal(token.accountId(), token.accessId(), token.channel(), token.nickname());
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
