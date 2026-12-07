package com.chelios.game.common.security;

import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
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
import java.util.Set;

/**
 * 签名校验过滤器。过滤器抛出的异常不会经过 @RestControllerAdvice，这里直接写统一响应体。
 */
@Slf4j
public class SignedApiFilter extends OncePerRequestFilter {

    public static final String PRINCIPAL_ATTRIBUTE = "gamePrincipal";

    private final SignatureVerifier verifier;
    private final ObjectMapper objectMapper;
    private final Set<String> excludedPaths;

    public SignedApiFilter(SignatureVerifier verifier, ObjectMapper objectMapper, Set<String> excludedPaths) {
        this.verifier = verifier;
        this.objectMapper = objectMapper;
        this.excludedPaths = excludedPaths == null ? Set.of() : excludedPaths;
    }

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        return excludedPaths.contains(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain)
            throws ServletException, IOException {
        GamePrincipal principal;
        try {
            principal = verifier.verify(request);
        } catch (BizException e) {
            log.debug("签名校验失败, uri={}, code={}, message={}", request.getRequestURI(),
                    e.getErrorCode().getCode(), e.getMessage());
            writeError(response, e);
            return;
        } catch (Exception e) {
            log.error("签名校验异常, uri={}", request.getRequestURI(), e);
            writeError(response, new BizException(ErrorCode.SYSTEM_ERROR));
            return;
        }

        request.setAttribute(PRINCIPAL_ATTRIBUTE, principal);
        GameContext.set(principal);
        try {
            chain.doFilter(request, response);
        } finally {
            GameContext.clear();
        }
    }

    private void writeError(HttpServletResponse response, BizException e) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(),
                ApiResult.fail(e.getErrorCode(), e.getMessage()));
    }
}
