package com.chelios.game.common.security;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.config.GameAuthProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * 请求签名校验单元测试，覆盖缺失请求头、时间偏差、签名错误、防重放与正常通过。
 */
@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class SignatureVerifierTest {

    private static final String ACCESS_ID = "access-1";
    private static final String SECRET = "request-secret";
    private static final String NONCE = "nonce-123456";

    @Mock
    private AccessTokenStore accessTokenStore;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private SignatureVerifier verifier;
    private MockHttpServletRequest request;
    private AccessToken token;

    @BeforeEach
    void setUp() {
        GameAuthProperties properties = new GameAuthProperties();
        verifier = new SignatureVerifier(accessTokenStore, redisTemplate, properties);
        request = new MockHttpServletRequest("GET", "/api/game/role/ping");
        long now = System.currentTimeMillis();
        token = new AccessToken(ACCESS_ID, 7, "password", "nick", SECRET, now, now + 60_000);
    }

    @Test
    void missingHeadersShouldBeRejected() {
        BizException error = assertThrows(BizException.class, () -> verifier.verify(request));
        assertEquals(ErrorCode.UNAUTHORIZED, error.getErrorCode());
    }

    @Test
    void staleTimestampShouldBeRejected() {
        signRequest(System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(10));
        BizException error = assertThrows(BizException.class, () -> verifier.verify(request));
        assertEquals(ErrorCode.SIGN_EXPIRED, error.getErrorCode());
    }

    @Test
    void invalidSignatureShouldBeRejected() {
        long timestamp = System.currentTimeMillis();
        signRequest(timestamp, "wrong-secret");
        when(accessTokenStore.get(ACCESS_ID)).thenReturn(Optional.of(token));

        BizException error = assertThrows(BizException.class, () -> verifier.verify(request));
        assertEquals(ErrorCode.SIGN_INVALID, error.getErrorCode());
    }

    @Test
    void replayedNonceShouldBeRejected() {
        long timestamp = System.currentTimeMillis();
        signRequest(timestamp);
        when(accessTokenStore.get(ACCESS_ID)).thenReturn(Optional.of(token));
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), anyString(), anyLong(), any(TimeUnit.class)))
                .thenReturn(false);

        BizException error = assertThrows(BizException.class, () -> verifier.verify(request));
        assertEquals(ErrorCode.SIGN_REPLAYED, error.getErrorCode());
    }

    @Test
    void validSignatureShouldReturnPrincipal() {
        long timestamp = System.currentTimeMillis();
        signRequest(timestamp);
        when(accessTokenStore.get(ACCESS_ID)).thenReturn(Optional.of(token));
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), anyString(), anyLong(), any(TimeUnit.class)))
                .thenReturn(true);

        GamePrincipal principal = verifier.verify(request);

        assertEquals(7, principal.accountId());
        assertEquals(ACCESS_ID, principal.accessId());
        assertEquals("password", principal.channel());
        assertEquals("nick", principal.nickname());
    }

    @Test
    void queryStringShouldBePartOfCanonicalString() {
        request.setQueryString("serverId=1");
        long timestamp = System.currentTimeMillis();
        signRequest(timestamp);
        when(accessTokenStore.get(ACCESS_ID)).thenReturn(Optional.of(token));
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), anyString(), anyLong(), any(TimeUnit.class)))
                .thenReturn(true);

        assertEquals(7, verifier.verify(request).accountId());
    }

    private void signRequest(long timestamp) {
        signRequest(timestamp, SECRET);
    }

    private void signRequest(long timestamp, String secret) {
        String path = request.getRequestURI();
        String query = request.getQueryString();
        if (query != null && !query.isBlank()) {
            path += "?" + query;
        }
        String sign = HmacSigner.signHex(secret,
                HmacSigner.canonical("GET", path, ACCESS_ID, timestamp, NONCE));
        request.addHeader(SignatureVerifier.HEADER_ACCESS_ID, ACCESS_ID);
        request.addHeader(SignatureVerifier.HEADER_TIMESTAMP, String.valueOf(timestamp));
        request.addHeader(SignatureVerifier.HEADER_NONCE, NONCE);
        request.addHeader(SignatureVerifier.HEADER_SIGN, sign);
    }
}
