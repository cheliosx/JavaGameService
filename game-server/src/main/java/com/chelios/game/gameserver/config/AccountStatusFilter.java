package com.chelios.game.gameserver.config;

import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.security.GameContext;
import com.chelios.game.gameserver.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 全局账号状态校验：签名通过后，所有游戏接口都确认账号未被封禁/禁用。
 * 依赖 Caffeine 缓存，命中时开销极小；后台封禁后通过 Redis 广播即时失效。
 */
@Slf4j
public class AccountStatusFilter extends OncePerRequestFilter {

    private final AccountService accountService;
    private final ObjectMapper objectMapper;

    public AccountStatusFilter(AccountService accountService, ObjectMapper objectMapper) {
        this.accountService = accountService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        return "OPTIONS".equalsIgnoreCase(request.getMethod())
                || "/api/game/health".equals(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain)
            throws ServletException, IOException {
        try {
            accountService.requireActive(GameContext.accountId());
        } catch (BizException e) {
            response.setStatus(HttpServletResponse.SC_OK);
            response.setCharacterEncoding("UTF-8");
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(response.getOutputStream(), ApiResult.fail(e.getErrorCode(), e.getMessage()));
            return;
        }
        chain.doFilter(request, response);
    }
}
