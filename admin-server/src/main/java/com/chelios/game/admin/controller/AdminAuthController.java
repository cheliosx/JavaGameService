package com.chelios.game.admin.controller;

import com.chelios.game.admin.dto.AdminLoginRequest;
import com.chelios.game.admin.dto.AdminLoginResponse;
import com.chelios.game.admin.dto.ChangePasswordRequest;
import com.chelios.game.admin.security.AdminContext;
import com.chelios.game.admin.security.AdminProfile;
import com.chelios.game.admin.security.OpLog;
import com.chelios.game.admin.service.AdminAuthService;
import com.chelios.game.common.api.ApiResult;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台认证接口，提供管理员登录、注销、当前账号与修改密码。
 */
@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService authService;

    @PostMapping("/login")
    public ApiResult<AdminLoginResponse> login(@Valid @RequestBody AdminLoginRequest request,
                                               HttpServletRequest httpRequest) {
        return ApiResult.ok(authService.login(request.username(), request.password(), httpRequest));
    }

    @PostMapping("/logout")
    public ApiResult<Void> logout(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            Claims claims = authService.parseToken(header.substring(7).trim());
            authService.logout(claims.getId(), claims.getExpiration().getTime());
        }
        return ApiResult.ok();
    }

    @GetMapping("/profile")
    public ApiResult<AdminProfile> profile() {
        return ApiResult.ok(AdminContext.require());
    }

    @PutMapping("/password")
    @OpLog(module = "认证", action = "修改密码")
    public ApiResult<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(AdminContext.require().id(), request);
        return ApiResult.ok();
    }
}
