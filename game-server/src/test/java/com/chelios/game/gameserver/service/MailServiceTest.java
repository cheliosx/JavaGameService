package com.chelios.game.gameserver.service;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.entity.PlayerMail;
import com.chelios.game.common.mapper.PlayerMailMapper;
import com.chelios.game.common.push.PushPublisher;
import com.chelios.game.common.push.PushType;
import com.chelios.game.common.service.MailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 邮件领域服务单元测试，覆盖发送、推送失败容错、列表查询、标记已读与未读统计。
 */
@ExtendWith(MockitoExtension.class)
class MailServiceTest {

    @Mock
    private PlayerMailMapper playerMailMapper;

    @Mock
    private PushPublisher pushPublisher;

    @InjectMocks
    private MailService mailService;

    @Test
    void sendShouldPersistAndPublishPrivateMessage() {
        PlayerMail mail = mailService.send(1L, 2L, " 补偿 ", "内容", "");

        assertEquals(1L, mail.getAccountId());
        assertEquals("补偿", mail.getTitle());
        assertEquals("SYSTEM", mail.getMailType());
        assertEquals(PlayerMail.STATUS_UNREAD, mail.getStatus());
        verify(playerMailMapper).insert(mail);
        verify(pushPublisher).publishPrivate(eq(1L), eq(PushType.MAIL), isNull(), eq(2L),
                eq("新邮件：补偿"), eq("补偿"), anyMap());
    }

    @Test
    void blankTitleOrContentShouldBeRejected() {
        BizException error = assertThrows(BizException.class,
                () -> mailService.send(1L, null, " ", "内容", "SYSTEM"));
        assertEquals(ErrorCode.PARAM_INVALID, error.getErrorCode());
        verify(playerMailMapper, never()).insert(any());
    }

    @Test
    void pushFailureShouldNotRollbackMail() {
        doThrow(new IllegalStateException("redis down"))
                .when(pushPublisher).publishPrivate(anyLong(), any(PushType.class),
                        any(), any(), anyString(), anyString(), anyMap());

        PlayerMail mail = mailService.send(1L, null, "标题", "内容", "REWARD");

        assertEquals("REWARD", mail.getMailType());
        verify(playerMailMapper).insert(mail);
    }

    @Test
    void listShouldClampAndReturnMapperResult() {
        PlayerMail mail = new PlayerMail();
        mail.setId(3L);
        when(playerMailMapper.selectList(any())).thenReturn(List.of(mail));

        List<PlayerMail> result = mailService.list(1L, 1000);

        assertEquals(1, result.size());
        assertEquals(3L, result.get(0).getId());
    }

    @Test
    void markReadShouldRejectForeignMail() {
        PlayerMail mail = new PlayerMail();
        mail.setId(9L);
        mail.setAccountId(1L);
        when(playerMailMapper.selectById(9L)).thenReturn(mail);

        BizException error = assertThrows(BizException.class, () -> mailService.markRead(9L, 2L));
        assertEquals(ErrorCode.MAIL_NOT_FOUND, error.getErrorCode());
        verify(playerMailMapper, never()).updateById(any());
    }

    @Test
    void markReadShouldSkipAlreadyReadMail() {
        PlayerMail mail = new PlayerMail();
        mail.setId(9L);
        mail.setAccountId(1L);
        mail.setStatus(PlayerMail.STATUS_READ);
        when(playerMailMapper.selectById(9L)).thenReturn(mail);

        mailService.markRead(9L, 1L);

        verify(playerMailMapper, never()).updateById(any());
    }

    @Test
    void unreadCountShouldQueryUnreadStatus() {
        when(playerMailMapper.selectCount(any())).thenReturn(4L);

        assertEquals(4L, mailService.unreadCount(1L));
    }
}
