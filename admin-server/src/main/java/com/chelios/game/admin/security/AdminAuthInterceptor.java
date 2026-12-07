package com.chelios.game.admin.security;

import com.chelios.game.admin.service.AdminAuthService;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 后台请求鉴权拦截器，负责 Bearer Token 校验、注销黑名单检查、权限快照加载与请求上下文写入。
 */
@Component
@RequiredArgsConstructor
public class AdminAuthInterceptor implements HandlerInterceptor {

    private final JwtService jwtService;
    private final AdminAuthService authService;

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                             @NonNull Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new BizException(ErrorCode.ADMIN_TOKEN_INVALID);
        }
        String token = header.substring(7).trim();
        Claims claims;
        try {
            claims = jwtService.parse(token);
        } catch (Exception e) {
            throw new BizException(ErrorCode.ADMIN_TOKEN_INVALID);
        }
        String jti = claims.getId();
        if (jti == null || authService.isBlacklisted(jti)) {
            throw new BizException(ErrorCode.ADMIN_TOKEN_INVALID);
        }
        long userId;
        try {
            userId = Long.parseLong(claims.getSubject());
        } catch (NumberFormatException e) {
            throw new BizException(ErrorCode.ADMIN_TOKEN_INVALID);
        }
        AdminContext.set(authService.profile(userId));
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                @NonNull Object handler, @Nullable Exception ex) {
        AdminContext.clear();
    }
}
