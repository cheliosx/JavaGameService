package com.chelios.game.admin.dto;

import com.chelios.game.common.entity.Announcement;

import java.util.List;

public record DashboardVO(
        long accountCount,
        long roleCount,
        long serverCount,
        long activeAnnouncementCount,
        long todayRegisterCount,
        long todayLoginCount,
        long onlineCount,
        List<Announcement> recentAnnouncements) {
}
