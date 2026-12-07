package com.chelios.game.admin.service;

import com.chelios.game.admin.dto.AnnouncementRequest;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.entity.Announcement;
import com.chelios.game.common.mapper.AnnouncementMapper;
import com.chelios.game.common.push.PushPublisher;
import com.chelios.game.common.push.PushType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 公告管理服务单元测试，覆盖时间校验、状态合法性、全渠道上线推送与渠道定向公告不广播。
 */
@ExtendWith(MockitoExtension.class)
class AnnouncementAdminServiceTest {

    @Mock
    private AnnouncementMapper announcementMapper;

    @Mock
    private PushPublisher pushPublisher;

    @InjectMocks
    private AnnouncementAdminService announcementAdminService;

    @Test
    void createShouldRejectEndTimeBeforeStartTime() {
        AnnouncementRequest request = request("*", LocalDateTime.of(2026, 2, 1, 0, 0),
                LocalDateTime.of(2026, 1, 1, 0, 0));

        BizException error = assertThrows(BizException.class,
                () -> announcementAdminService.create(request));

        assertEquals(ErrorCode.PARAM_INVALID, error.getErrorCode());
        verify(announcementMapper, never()).insert(any());
    }

    @Test
    void updateStatusShouldRejectMissingAnnouncement() {
        when(announcementMapper.selectById(9L)).thenReturn(null);

        assertEquals(ErrorCode.NOT_FOUND, assertThrows(BizException.class,
                () -> announcementAdminService.updateStatus(9L, 1)).getErrorCode());
    }

    @Test
    void allChannelAnnouncementShouldPushOnPublish() {
        Announcement announcement = announcement("*");
        when(announcementMapper.selectById(1L)).thenReturn(announcement);

        announcementAdminService.updateStatus(1L, 1);

        verify(announcementMapper).updateById(any(Announcement.class));
        verify(pushPublisher).publishGlobal(eq(PushType.ANNOUNCEMENT), isNull(), isNull(),
                eq("公告"), eq("内容"), anyMap());
    }

    @Test
    void channelScopedAnnouncementShouldNotBroadcast() {
        when(announcementMapper.selectById(1L)).thenReturn(announcement("wechat_mini"));

        announcementAdminService.updateStatus(1L, 1);

        verify(announcementMapper).updateById(any(Announcement.class));
        verifyNoInteractions(pushPublisher);
    }

    @Test
    void invalidStatusShouldBeRejected() {
        assertEquals(ErrorCode.PARAM_INVALID, assertThrows(BizException.class,
                () -> announcementAdminService.updateStatus(1L, 2)).getErrorCode());
        verifyNoInteractions(announcementMapper, pushPublisher);
    }

    private AnnouncementRequest request(String scope, LocalDateTime start, LocalDateTime end) {
        return new AnnouncementRequest("公告", "内容", 1, scope, 0, 10, start, end);
    }

    private Announcement announcement(String scope) {
        Announcement announcement = new Announcement();
        announcement.setId(1L);
        announcement.setTitle("公告");
        announcement.setContent("内容");
        announcement.setChannelScope(scope);
        return announcement;
    }
}
