package com.chelios.game.login.service;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.channel.Channel;
import com.chelios.game.common.entity.Account;
import com.chelios.game.common.mapper.AccountMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 登录服账号领域服务单元测试，覆盖注册、重复用户名、缓存读取与账号状态校验。
 */
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private AccountCache accountCache;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AccountService accountService;

    private Account account;

    @BeforeEach
    void setUp() {
        account = new Account();
        account.setId(1L);
        account.setChannel(Channel.PASSWORD.getCode());
        account.setExternalId("player_01");
        account.setUsername("player_01");
        account.setNickname("昵称");
        account.setStatus(Account.STATUS_NORMAL);
    }

    @Test
    void registerShouldCreateAndCacheAccount() {
        when(accountCache.getByExternal(Channel.PASSWORD.getCode(), "player_01")).thenReturn(null);
        when(accountMapper.selectByUsername("player_01")).thenReturn(null);
        when(passwordEncoder.encode("secret123")).thenReturn("encoded");

        LoginAccount result = accountService.register("  PLAYER_01 ", "secret123", null, "10.0.0.1");

        assertTrue(result.newUser());
        assertEquals("player_01", result.account().getUsername());
        assertEquals("player_01", result.account().getNickname());
        assertEquals("encoded", result.account().getPasswordHash());
        assertEquals(Account.STATUS_NORMAL, result.account().getStatus());
        verify(accountMapper).insert(result.account());
        verify(accountCache).put(result.account());
    }

    @Test
    void registerShouldRejectDuplicateUsername() {
        when(accountCache.getByExternal(Channel.PASSWORD.getCode(), "player_01")).thenReturn(account);

        BizException error = assertThrows(BizException.class,
                () -> accountService.register("player_01", "secret123", "昵称", null));

        assertEquals(ErrorCode.USERNAME_EXISTS, error.getErrorCode());
        verify(accountMapper, never()).insert(any(Account.class));
    }

    @Test
    void registerShouldUseCustomNicknameWhenProvided() {
        when(accountCache.getByExternal(Channel.PASSWORD.getCode(), "player_01")).thenReturn(null);
        when(accountMapper.selectByUsername("player_01")).thenReturn(null);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");

        LoginAccount result = accountService.register("player_01", "secret123", "  自定义昵称 ", "");

        assertEquals("自定义昵称", result.account().getNickname());
        assertEquals("", result.account().getRegisterIp());
    }

    @Test
    void findByIdShouldPreferCache() {
        when(accountCache.getById(1L)).thenReturn(account);

        assertEquals(account, accountService.findById(1L));
        verify(accountMapper, never()).selectById(any());
    }

    @Test
    void requireActiveShouldRejectBannedAndDisabledAccounts() {
        account.setStatus(Account.STATUS_BANNED);
        assertEquals(ErrorCode.ACCOUNT_BANNED,
                assertThrows(BizException.class, () -> accountService.requireActive(account)).getErrorCode());

        account.setStatus(Account.STATUS_DISABLED);
        assertEquals(ErrorCode.ACCOUNT_DISABLED,
                assertThrows(BizException.class, () -> accountService.requireActive(account)).getErrorCode());

        account.setStatus(Account.STATUS_NORMAL);
        accountService.requireActive(account);
        assertEquals(ErrorCode.NOT_FOUND,
                assertThrows(BizException.class, () -> accountService.requireActive(null)).getErrorCode());
    }
}
