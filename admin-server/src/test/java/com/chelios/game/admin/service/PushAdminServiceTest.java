package com.chelios.game.admin.service;

import com.chelios.game.admin.dto.GlobalPushRequest;
import com.chelios.game.admin.dto.UserPushRequest;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.entity.Account;
import com.chelios.game.common.mapper.AccountMapper;
import com.chelios.game.common.push.PushPublisher;
import com.chelios.game.common.push.PushType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 后台推送服务单元测试，覆盖默认类型、类型白名单、账号存在性校验与定向投递。
 */
@ExtendWith(MockitoExtension.class)
class PushAdminServiceTest {

    @Mock
    private PushPublisher pushPublisher;

    @Mock
    private AccountMapper accountMapper;

    @InjectMocks
    private PushAdminService pushAdminService;

    @Test
    void globalShouldDefaultToSystemAndTrimTitle() {
        pushAdminService.global(new GlobalPushRequest(null, "  标题  ", "内容"));

        verify(pushPublisher).publishGlobal(eq(PushType.SYSTEM), isNull(), isNull(),
                eq("标题"), eq("内容"), anyMap());
    }

    @Test
    void globalShouldRejectPrivateOnlyType() {
        BizException error = assertThrows(BizException.class,
                () -> pushAdminService.global(new GlobalPushRequest("MAIL", "标题", "内容")));

        assertEquals(ErrorCode.PARAM_INVALID, error.getErrorCode());
        verify(pushPublisher, never()).publishGlobal(any(), any(), any(), anyString(), anyString(), anyMap());
    }

    @Test
    void toUserShouldRejectMissingAccount() {
        when(accountMapper.selectById(9L)).thenReturn(null);

        assertEquals(ErrorCode.NOT_FOUND, assertThrows(BizException.class,
                () -> pushAdminService.toUser(new UserPushRequest(9L, null, "标题", "内容"))).getErrorCode());
        verify(pushPublisher, never()).publishPrivate(anyLong(), any(), any(), any(), anyString(), anyString(), anyMap());
    }

    @Test
    void toUserShouldPublishPrivateMessage() {
        when(accountMapper.selectById(9L)).thenReturn(new Account());

        pushAdminService.toUser(new UserPushRequest(9L, "mail", " 标题 ", "内容"));

        verify(pushPublisher).publishPrivate(eq(9L), eq(PushType.MAIL), isNull(), isNull(),
                eq("标题"), eq("内容"), anyMap());
    }
}
