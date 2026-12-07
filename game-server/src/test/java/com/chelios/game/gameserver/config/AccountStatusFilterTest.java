package com.chelios.game.gameserver.config;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.security.GameContext;
import com.chelios.game.common.security.GamePrincipal;
import com.chelios.game.gameserver.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * 游戏服账号状态过滤器单元测试，覆盖正常放行、封禁响应与健康检查白名单。
 */
@ExtendWith(MockitoExtension.class)
class AccountStatusFilterTest {

    @Mock
    private AccountService accountService;

    @Mock
    private FilterChain chain;

    private AccountStatusFilter filter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        filter = new AccountStatusFilter(accountService, new ObjectMapper());
        request = new MockHttpServletRequest("GET", "/api/game/role/ping");
        response = new MockHttpServletResponse();
        GameContext.set(new GamePrincipal(7L, "access-7", "password", "nick"));
    }

    @AfterEach
    void tearDown() {
        GameContext.clear();
    }

    @Test
    void activeAccountShouldPassThrough() throws Exception {
        filter.doFilter(request, response, chain);

        verify(accountService).requireActive(7L);
        verify(chain).doFilter(request, response);
    }

    @Test
    void bannedAccountShouldWriteErrorAndSkipChain() throws Exception {
        doThrow(new BizException(ErrorCode.ACCOUNT_BANNED)).when(accountService).requireActive(7L);

        filter.doFilter(request, response, chain);

        assertEquals(200, response.getStatus());
        assertTrue(response.getContentAsString().contains("\"code\":40300"));
        verify(chain, never()).doFilter(request, response);
    }

    @Test
    void healthPathShouldSkipAccountCheck() throws Exception {
        MockHttpServletRequest health = new MockHttpServletRequest("GET", "/api/game/health");

        filter.doFilter(health, response, chain);

        verify(accountService, never()).requireActive(7L);
        verify(chain).doFilter(health, response);
    }
}
