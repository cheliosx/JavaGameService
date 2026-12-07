package com.chelios.game.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chelios.game.admin.dto.AnnouncementRequest;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.api.PageResult;
import com.chelios.game.common.entity.Announcement;
import com.chelios.game.common.mapper.AnnouncementMapper;
import com.chelios.game.common.push.PushPublisher;
import com.chelios.game.common.push.PushType;
import com.chelios.game.common.util.ChannelScopes;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnnouncementAdminService {

    private final AnnouncementMapper announcementMapper;
    private final PushPublisher pushPublisher;

    public PageResult<Announcement> page(int pageNo, int pageSize, String keyword,
                                        Integer status, Integer type, String channel) {
        LambdaQueryWrapper<Announcement> query = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            query.like(Announcement::getTitle, keyword.trim());
        }
        if (status != null) {
            query.eq(Announcement::getStatus, status);
        }
        if (type != null) {
            query.eq(Announcement::getType, type);
        }
        if (channel != null && !channel.isBlank()) {
            query.apply("(channel_scope = '*' or find_in_set({0}, channel_scope))", channel.trim());
        }
        query.orderByDesc(Announcement::getPriority).orderByDesc(Announcement::getId);
        Page<Announcement> page = announcementMapper.selectPage(
                new Page<>(Math.max(1, pageNo), Math.min(Math.max(1, pageSize), 100)), query);
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), page.getRecords());
    }

    @Transactional
    public Announcement create(AnnouncementRequest request) {
        validateTime(request);
        Announcement announcement = new Announcement();
        apply(announcement, request);
        announcement.setCreatedAt(LocalDateTime.now());
        announcementMapper.insert(announcement);
        return announcement;
    }

    @Transactional
    public void update(long id, AnnouncementRequest request) {
        Announcement existing = announcementMapper.selectById(id);
        if (existing == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "公告不存在");
        }
        validateTime(request);
        Announcement patch = new Announcement();
        patch.setId(id);
        apply(patch, request);
        announcementMapper.updateById(patch);
    }

    @Transactional
    public void updateStatus(long id, int status) {
        if (status != 0 && status != 1) {
            throw new BizException(ErrorCode.PARAM_INVALID, "公告状态不合法");
        }
        Announcement existing = announcementMapper.selectById(id);
        if (existing == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "公告不存在");
        }
        Announcement patch = new Announcement();
        patch.setId(id);
        patch.setStatus(status);
        announcementMapper.updateById(patch);

        if (status == 1 && (existing.getChannelScope() == null
                || ChannelScopes.ALL.equals(existing.getChannelScope()))) {
            try {
                pushPublisher.publishGlobal(PushType.ANNOUNCEMENT, null, null,
                        existing.getTitle(), existing.getContent(),
                        Map.of("announcementId", String.valueOf(id),
                                "channelScope", existing.getChannelScope() == null ? "*" : existing.getChannelScope()));
            } catch (Exception e) {
                log.warn("公告上线推送失败, id={}", id, e);
            }
        }
    }

    @Transactional
    public void delete(long id) {
        announcementMapper.deleteById(id);
    }

    private void apply(Announcement announcement, AnnouncementRequest request) {
        announcement.setTitle(request.title().trim());
        announcement.setContent(request.content());
        announcement.setType(request.type() == null ? 1 : request.type());
        announcement.setChannelScope(ChannelScopes.normalize(request.channelScope()));
        announcement.setStatus(request.status() == null ? 0 : (request.status() == 1 ? 1 : 0));
        announcement.setPriority(request.priority() == null ? 0 : request.priority());
        announcement.setStartTime(request.startTime());
        announcement.setEndTime(request.endTime());
    }

    private void validateTime(AnnouncementRequest request) {
        if (request.startTime() != null && request.endTime() != null
                && request.endTime().isBefore(request.startTime())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "结束时间不能早于开始时间");
        }
    }
}
