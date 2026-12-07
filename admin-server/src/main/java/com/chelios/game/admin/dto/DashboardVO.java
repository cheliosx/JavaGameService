package com.chelios.game.admin.dto;

import com.chelios.game.common.entity.Announcement;

import java.util.List;

/**
 * 仪表盘视图对象，汇总核心运营指标与最近公告。
 */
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
