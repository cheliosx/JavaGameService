package com.chelios.game.login.controller;

import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.channel.Channel;
import com.chelios.game.common.security.GameContext;
import com.chelios.game.login.dto.LoginResponse;
import com.chelios.game.login.dto.MeResponse;
import com.chelios.game.login.dto.PasswordLoginRequest;
import com.chelios.game.login.dto.RegisterRequest;
import com.chelios.game.login.dto.ThirdLoginRequest;
import com.chelios.game.login.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录服认证接口，提供注册、密码登录、第三方登录、当前账号、刷新与注销。
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResult<LoginResponse> register(@Valid @RequestBody RegisterRequest request,
                                             HttpServletRequest httpRequest) {
        return ApiResult.ok(authService.register(request, httpRequest));
    }

    @PostMapping("/login/password")
    public ApiResult<LoginResponse> loginPassword(@Valid @RequestBody PasswordLoginRequest request,
                                                  HttpServletRequest httpRequest) {
        return ApiResult.ok(authService.loginPassword(request, httpRequest));
    }

    @PostMapping("/login/wechat")
    public ApiResult<LoginResponse> loginWechat(@Valid @RequestBody ThirdLoginRequest request,
                                                HttpServletRequest httpRequest) {
        return ApiResult.ok(authService.loginThirdParty(Channel.WECHAT_MINI, request, httpRequest));
    }

    @PostMapping("/login/douyin")
    public ApiResult<LoginResponse> loginDouyin(@Valid @RequestBody ThirdLoginRequest request,
                                                HttpServletRequest httpRequest) {
        return ApiResult.ok(authService.loginThirdParty(Channel.DOUYIN_MINI, request, httpRequest));
    }

    @PostMapping("/login/google")
    public ApiResult<LoginResponse> loginGoogle(@Valid @RequestBody ThirdLoginRequest request,
                                                HttpServletRequest httpRequest) {
        return ApiResult.ok(authService.loginThirdParty(Channel.GOOGLE, request, httpRequest));
    }

    @PostMapping("/login/ios")
    public ApiResult<LoginResponse> loginIos(@Valid @RequestBody ThirdLoginRequest request,
                                             HttpServletRequest httpRequest) {
        return ApiResult.ok(authService.loginThirdParty(Channel.APPLE_IOS, request, httpRequest));
    }

    /**
     * 通用第三方登录入口，新增渠道无需新增 Controller，扩展 ThirdPartyLoginProvider 即可。
     */
    @PostMapping("/login/third/{channel}")
    public ApiResult<LoginResponse> loginThird(@PathVariable String channel,
                                               @Valid @RequestBody ThirdLoginRequest request,
                                               HttpServletRequest httpRequest) {
        return ApiResult.ok(authService.loginThirdParty(
                Channel.fromCode(channel), request, httpRequest));
    }

    @GetMapping("/me")
    public ApiResult<MeResponse> me() {
        return ApiResult.ok(authService.me(GameContext.require()));
    }

    @PostMapping("/refresh")
    public ApiResult<LoginResponse> refresh() {
        return ApiResult.ok(authService.refresh(GameContext.require()));
    }

    @PostMapping("/logout")
    public ApiResult<Void> logout() {
        authService.logout(GameContext.require());
        return ApiResult.ok();
    }
}
