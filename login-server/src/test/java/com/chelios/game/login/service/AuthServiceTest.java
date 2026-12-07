package com.chelios.game.login.service;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.channel.Channel;
import com.chelios.game.common.entity.Account;
import com.chelios.game.common.security.AccessToken;
import com.chelios.game.common.security.AccessTokenStore;
import com.chelios.game.common.security.GamePrincipal;
import com.chelios.game.login.dto.LoginResponse;
import com.chelios.game.login.dto.PasswordLoginRequest;
import com.chelios.game.login.dto.RegisterRequest;
import com.chelios.game.login.dto.ThirdLoginRequest;
import com.chelios.game.login.provider.ThirdPartyLoginProviderRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 登录编排单元测试，覆盖注册、密码登录、第三方渠道限制、刷新轮换与注销。
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AccountService accountService;

    @Mock
    private AccessTokenStore accessTokenStore;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private LoginAttemptGuard attemptGuard;

    @Mock
    private LoginLogService loginLogService;

    @Mock
    private ThirdPartyLoginProviderRegistry providerRegistry;

    @InjectMocks
    private AuthService authService;

    private Account account;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        account = new Account();
        account.setId(1L);
        account.setChannel(Channel.PASSWORD.getCode());
        account.setUsername("player_01");
        account.setNickname("昵称");
        account.setPasswordHash("hash");
        account.setAvatar("");
        account.setStatus(Account.STATUS_NORMAL);
        request = new MockHttpServletRequest();
        request.setRemoteAddr("10.0.0.8");
    }

    @Test
    void registerShouldIssueTokenAndRecordSuccess() {
        when(accountService.register("player_01", "secret123", "昵称", "10.0.0.8"))
                .thenReturn(new LoginAccount(account, true));
        when(accessTokenStore.issue(1L, Channel.PASSWORD, "昵称"))
                .thenReturn(token("access-new", "secret-new"));

        LoginResponse response = authService.register(
                new RegisterRequest("player_01", "secret123", "昵称"), request);

        assertEquals("1", response.accountId());
        assertEquals("access-new", response.accessId());
        assertTrue(response.newUser());
        verify(loginLogService).record(1L, Channel.PASSWORD.getCode(), "10.0.0.8",
                "", true, "register");
    }

    @Test
    void passwordLoginShouldSucceedAndTouchLogin() {
        when(accountService.findByUsername("player_01")).thenReturn(account);
        when(passwordEncoder.matches("secret123", "hash")).thenReturn(true);
        when(accessTokenStore.issue(1L, Channel.PASSWORD, "昵称"))
                .thenReturn(token("access-login", "secret-login"));

        LoginResponse response = authService.loginPassword(
                new PasswordLoginRequest("PLAYER_01 ", "secret123"), request);

        assertEquals("access-login", response.accessId());
        assertFalse(response.newUser());
        verify(attemptGuard).onSuccess(Channel.PASSWORD, "player_01");
        verify(accountService).touchLogin(account, "10.0.0.8");
        verify(loginLogService).record(1L, Channel.PASSWORD.getCode(), "10.0.0.8",
                "", true, "password");
    }

    @Test
    void wrongPasswordShouldRecordFailure() {
        when(accountService.findByUsername("player_01")).thenReturn(account);
        when(passwordEncoder.matches("bad-password", "hash")).thenReturn(false);

        BizException error = assertThrows(BizException.class, () -> authService.loginPassword(
                new PasswordLoginRequest("player_01", "bad-password"), request));

        assertEquals(ErrorCode.PASSWORD_INVALID, error.getErrorCode());
        verify(attemptGuard).onFailure(Channel.PASSWORD, "player_01");
        verify(accessTokenStore, never()).issue(anyLong(), any(Channel.class), anyString());
    }

    @Test
    void unknownAccountShouldRecordFailureWithoutAccountId() {
        when(accountService.findByUsername("missing")).thenReturn(null);

        assertEquals(ErrorCode.PASSWORD_INVALID, assertThrows(BizException.class,
                () -> authService.loginPassword(new PasswordLoginRequest("missing", "secret123"), request))
                .getErrorCode());
        verify(attemptGuard).onFailure(Channel.PASSWORD, "missing");
        verify(loginLogService).record(isNull(), eq(Channel.PASSWORD.getCode()), eq("10.0.0.8"),
                eq(""), eq(false), eq("账号或密码错误"));
    }

    @Test
    void thirdPartyLoginShouldRejectPasswordChannel() {
        BizException error = assertThrows(BizException.class,
                () -> authService.loginThirdParty(Channel.PASSWORD,
                        new ThirdLoginRequest("code", null, null, null), request));

        assertEquals(ErrorCode.CHANNEL_NOT_SUPPORTED, error.getErrorCode());
        verify(providerRegistry, never()).get(any(Channel.class));
    }

    @Test
    void refreshShouldRotateTokenAndRevokeOldAccessId() {
        when(accountService.findById(1L)).thenReturn(account);
        when(accessTokenStore.issue(1L, Channel.PASSWORD, "昵称"))
                .thenReturn(token("access-rotated", "secret-rotated"));

        LoginResponse response = authService.refresh(
                new GamePrincipal(1L, "access-old", Channel.PASSWORD.getCode(), "昵称"));

        assertEquals("access-rotated", response.accessId());
        verify(accessTokenStore).revoke("access-old");
        verify(accessTokenStore, never()).get(anyString());
    }

    @Test
    void meShouldLoadTokenAndAccount() {
        when(accessTokenStore.get("access-old")).thenReturn(Optional.of(token("access-old", "secret")));
        when(accountService.findById(1L)).thenReturn(account);

        assertEquals("1", authService.me(
                new GamePrincipal(1L, "access-old", Channel.PASSWORD.getCode(), "昵称")).accountId());
    }

    private AccessToken token(String accessId, String secret) {
        long now = System.currentTimeMillis();
        return new AccessToken(accessId, 1L, Channel.PASSWORD.getCode(), "昵称", secret, now, now + 60_000);
    }
}
