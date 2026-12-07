package com.chelios.game.login.service;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.channel.Channel;
import com.chelios.game.common.entity.Account;
import com.chelios.game.common.security.AccessToken;
import com.chelios.game.common.security.AccessTokenStore;
import com.chelios.game.common.security.GamePrincipal;
import com.chelios.game.common.util.Inputs;
import com.chelios.game.common.util.RequestUtils;
import com.chelios.game.login.dto.LoginResponse;
import com.chelios.game.login.dto.MeResponse;
import com.chelios.game.login.dto.PasswordLoginRequest;
import com.chelios.game.login.dto.RegisterRequest;
import com.chelios.game.login.dto.ThirdLoginRequest;
import com.chelios.game.login.provider.ThirdPartyLoginProvider;
import com.chelios.game.login.provider.ThirdPartyLoginProviderRegistry;
import com.chelios.game.login.provider.ThirdPartyLoginRequest;
import com.chelios.game.login.provider.ThirdPartyUser;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 登录编排：校验凭证 → 账号落库/读取 → 签发 accessId + secret → 记录流水。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AccountService accountService;
    private final AccessTokenStore accessTokenStore;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptGuard attemptGuard;
    private final LoginLogService loginLogService;
    private final ThirdPartyLoginProviderRegistry providerRegistry;

    public LoginResponse register(RegisterRequest request, HttpServletRequest httpRequest) {
        String ip = RequestUtils.clientIp(httpRequest);
        String userAgent = RequestUtils.userAgent(httpRequest);
        LoginAccount loginAccount = accountService.register(
                request.username(), request.password(), request.nickname(), ip);
        Account account = loginAccount.account();
        AccessToken token = accessTokenStore.issue(account.getId(),
                Channel.PASSWORD, account.getNickname());
        loginLogService.record(account.getId(), account.getChannel(), ip, userAgent, true, "register");
        return toResponse(loginAccount, token);
    }

    public LoginResponse loginPassword(PasswordLoginRequest request, HttpServletRequest httpRequest) {
        Channel channel = Channel.PASSWORD;
        String username = request.username().trim().toLowerCase();
        String ip = RequestUtils.clientIp(httpRequest);
        String userAgent = RequestUtils.userAgent(httpRequest);

        attemptGuard.check(channel, username);
        Account account = accountService.findByUsername(username);
        if (account == null || account.getPasswordHash() == null
                || !passwordEncoder.matches(request.password(), account.getPasswordHash())) {
            attemptGuard.onFailure(channel, username);
            loginLogService.record(account == null ? null : account.getId(), channel.getCode(),
                    ip, userAgent, false, "账号或密码错误");
            throw new BizException(ErrorCode.PASSWORD_INVALID);
        }
        attemptGuard.onSuccess(channel, username);
        accountService.requireActive(account);
        accountService.touchLogin(account, ip);

        AccessToken token = accessTokenStore.issue(account.getId(), channel, account.getNickname());
        loginLogService.record(account.getId(), channel.getCode(), ip, userAgent, true, "password");
        return toResponse(new LoginAccount(account, false), token);
    }

    public LoginResponse loginThirdParty(Channel channel, ThirdLoginRequest request,
                                         HttpServletRequest httpRequest) {
        if (!channel.isThirdParty()) {
            throw new BizException(ErrorCode.CHANNEL_NOT_SUPPORTED);
        }
        ThirdPartyLoginProvider provider = providerRegistry.get(channel);
        ThirdPartyUser user = provider.login(new ThirdPartyLoginRequest(
                request.code(), request.anonymousCode(), request.nickname(), request.avatar()));

        String ip = RequestUtils.clientIp(httpRequest);
        String userAgent = RequestUtils.userAgent(httpRequest);
        LoginAccount loginAccount = accountService.findOrCreateThirdParty(channel, user, ip);
        Account account = loginAccount.account();
        accountService.requireActive(account);
        accountService.touchLogin(account, ip);

        AccessToken token = accessTokenStore.issue(account.getId(), channel, account.getNickname());
        loginLogService.record(account.getId(), channel.getCode(), ip, userAgent, true,
                loginAccount.newUser() ? "third-party-register" : "third-party");
        return toResponse(loginAccount, token);
    }

    /**
     * 刷新会同时轮换 accessId 与 secret，旧凭证立即失效。
     */
    public LoginResponse refresh(GamePrincipal principal) {
        Account account = accountService.findById(principal.accountId());
        accountService.requireActive(account);
        Channel channel = Channel.fromCode(principal.channel());
        AccessToken newToken = accessTokenStore.issue(account.getId(), channel, account.getNickname());
        accessTokenStore.revoke(principal.accessId());
        return toResponse(new LoginAccount(account, false), newToken);
    }

    public MeResponse me(GamePrincipal principal) {
        AccessToken token = accessTokenStore.get(principal.accessId())
                .orElseThrow(() -> new BizException(ErrorCode.TOKEN_EXPIRED));
        Account account = accountService.findById(principal.accountId());
        accountService.requireActive(account);
        return new MeResponse(String.valueOf(account.getId()), token.accessId(),
                account.getChannel(), account.getNickname(), account.getAvatar(), token.expiresAt());
    }

    public void logout(GamePrincipal principal) {
        accessTokenStore.revoke(principal.accessId());
    }

    private LoginResponse toResponse(LoginAccount loginAccount, AccessToken token) {
        Account account = loginAccount.account();
        return new LoginResponse(
                String.valueOf(account.getId()),
                token.accessId(),
                token.secret(),
                account.getChannel(),
                account.getNickname(),
                account.getAvatar(),
                token.expiresAt(),
                loginAccount.newUser());
    }
}
