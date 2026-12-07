package com.chelios.game.login.service;

import com.chelios.game.common.channel.Channel;
import com.chelios.game.common.entity.Announcement;
import com.chelios.game.common.mapper.AnnouncementMapper;
import com.chelios.game.login.dto.AnnouncementVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 登录服公告查询单元测试，覆盖渠道透传、数量上限与视图映射。
 */
@ExtendWith(MockitoExtension.class)
class AnnouncementServiceTest {

    @Mock
    private AnnouncementMapper announcementMapper;

    @InjectMocks
    private AnnouncementService announcementService;

    @Test
    void shouldMapAnnouncementAndPassLimit() {
        Announcement item = new Announcement();
        item.setId(2L);
        item.setTitle("维护公告");
        item.setContent("内容");
        item.setType(3);
        item.setPriority(10);
        item.setStartTime(LocalDateTime.of(2026, 1, 1, 0, 0));
        item.setEndTime(LocalDateTime.of(2026, 1, 2, 0, 0));
        item.setCreatedAt(LocalDateTime.of(2025, 12, 31, 0, 0));
        when(announcementMapper.selectForChannel("douyin_mini", 20)).thenReturn(List.of(item));

        List<AnnouncementVO> result = announcementService.list(Channel.DOUYIN_MINI, 20);

        assertEquals(1, result.size());
        assertEquals("维护公告", result.get(0).title());
        assertEquals(3, result.get(0).type());
        verify(announcementMapper).selectForChannel("douyin_mini", 20);
    }

    @Test
    void limitShouldBeClampedToOneAndFifty() {
        when(announcementMapper.selectForChannel("wechat_mini", 1)).thenReturn(List.of());
        when(announcementMapper.selectForChannel("wechat_mini", 50)).thenReturn(List.of());

        assertTrue(announcementService.list(Channel.WECHAT_MINI, 0).isEmpty());
        assertTrue(announcementService.list(Channel.WECHAT_MINI, 100).isEmpty());
    }
}
