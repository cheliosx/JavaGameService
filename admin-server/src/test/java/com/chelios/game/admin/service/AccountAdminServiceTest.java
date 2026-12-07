package com.chelios.game.admin.service;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.cache.CacheEvictPublisher;
import com.chelios.game.common.entity.Account;
import com.chelios.game.common.mapper.AccountMapper;
import com.chelios.game.common.mapper.PlayerRoleMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 后台账号管理服务单元测试，覆盖详情不存在、非法状态与状态变更后的缓存失效。
 */
@ExtendWith(MockitoExtension.class)
class AccountAdminServiceTest {

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private PlayerRoleMapper playerRoleMapper;

    @Mock
    private CacheEvictPublisher cacheEvictPublisher;

    @InjectMocks
    private AccountAdminService accountAdminService;

    @Test
    void detailShouldRejectMissingAccount() {
        when(accountMapper.selectById(9L)).thenReturn(null);

        BizException error = assertThrows(BizException.class, () -> accountAdminService.detail(9L));

        assertEquals(ErrorCode.NOT_FOUND, error.getErrorCode());
        verify(playerRoleMapper, never()).selectList(any());
    }

    @Test
    void updateStatusShouldRejectInvalidStatus() {
        BizException error = assertThrows(BizException.class,
                () -> accountAdminService.updateStatus(1L, 9));

        assertEquals(ErrorCode.PARAM_INVALID, error.getErrorCode());
        verify(accountMapper, never()).updateById(any());
    }

    @Test
    void updateStatusShouldPersistAndEvictCache() {
        Account account = new Account();
        account.setId(1L);
        when(accountMapper.selectById(1L)).thenReturn(account);

        accountAdminService.updateStatus(1L, Account.STATUS_BANNED);

        verify(accountMapper).updateById(any(Account.class));
        verify(cacheEvictPublisher).evictAccount(1L);
    }

    @Test
    void updateStatusShouldRejectMissingAccount() {
        when(accountMapper.selectById(1L)).thenReturn(null);

        assertEquals(ErrorCode.NOT_FOUND, assertThrows(BizException.class,
                () -> accountAdminService.updateStatus(1L, Account.STATUS_BANNED)).getErrorCode());
        verify(cacheEvictPublisher, never()).evictAccount(anyLong());
    }
}
