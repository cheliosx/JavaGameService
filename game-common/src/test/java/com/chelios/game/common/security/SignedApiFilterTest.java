package com.chelios.game.common.security;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 签名过滤器单元测试，覆盖鉴权失败响应、正常放行、上下文清理与白名单路径。
 */
@ExtendWith(MockitoExtension.class)
class SignedApiFilterTest {

    @Mock
    private SignatureVerifier verifier;

    @Mock
    private FilterChain chain;

    private ObjectMapper objectMapper;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        request = new MockHttpServletRequest("GET", "/api/game/role/list");
        response = new MockHttpServletResponse();
    }

    @Test
    void failedVerificationShouldWriteErrorAndSkipChain() throws Exception {
        SignedApiFilter filter = new SignedApiFilter(verifier, objectMapper, Set.of());
        when(verifier.verify(request)).thenThrow(new BizException(ErrorCode.UNAUTHORIZED, "缺少签名请求头"));

        filter.doFilter(request, response, chain);

        assertEquals(200, response.getStatus());
        assertTrue(java.util.Objects.requireNonNull(response.getContentType()).startsWith("application/json"));
        assertEquals(true, response.getContentAsString().contains("\"code\":40100"));
        verify(chain, never()).doFilter(request, response);
    }

    @Test
    void validRequestShouldSetContextAndClearAfterChain() throws Exception {
        SignedApiFilter filter = new SignedApiFilter(verifier, objectMapper, Set.of());
        GamePrincipal principal = new GamePrincipal(9, "access-9", "password", "nick");
        when(verifier.verify(request)).thenReturn(principal);
        AtomicReference<GamePrincipal> seen = new AtomicReference<>();
        doAnswer(invocation -> {
            seen.set(GameContext.get());
            return null;
        }).when(chain).doFilter(request, response);

        filter.doFilter(request, response, chain);

        assertSame(principal, seen.get());
        assertNull(GameContext.get());
    }

    @Test
    void excludedPathShouldSkipVerification() throws Exception {
        SignedApiFilter filter = new SignedApiFilter(verifier, objectMapper, Set.of("/api/game/health"));
        MockHttpServletRequest health = new MockHttpServletRequest("GET", "/api/game/health");

        filter.doFilter(health, response, chain);

        verify(verifier, never()).verify(health);
        verify(chain).doFilter(health, response);
    }

    @Test
    void unexpectedExceptionShouldBecomeSystemError() throws Exception {
        SignedApiFilter filter = new SignedApiFilter(verifier, objectMapper, Set.of());
        when(verifier.verify(request)).thenThrow(new IllegalStateException("redis down"));

        filter.doFilter(request, response, chain);

        assertEquals(true, response.getContentAsString().contains("\"code\":50000"));
        verify(chain, never()).doFilter(request, response);
    }
}
