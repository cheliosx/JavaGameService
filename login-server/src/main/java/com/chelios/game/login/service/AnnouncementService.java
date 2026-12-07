package com.chelios.game.login.service;

import com.chelios.game.common.channel.Channel;
import com.chelios.game.common.mapper.AnnouncementMapper;
import com.chelios.game.login.dto.AnnouncementVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementMapper announcementMapper;

    public List<AnnouncementVO> list(Channel channel, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        return announcementMapper.selectForChannel(channel.getCode(), safeLimit).stream()
                .map(item -> new AnnouncementVO(
                        item.getId(),
                        item.getTitle(),
                        item.getContent(),
                        item.getType(),
                        item.getPriority(),
                        item.getStartTime(),
                        item.getEndTime(),
                        item.getCreatedAt()))
                .toList();
    }
}
