package com.chelios.game.login.dto;

import java.time.LocalDateTime;

/**
 * 公告视图对象，承载登录服返回给客户端的公告标题、内容与生效时间。
 */
public record AnnouncementVO(
        Long id,
        String title,
        String content,
        Integer type,
        Integer priority,
        LocalDateTime startTime,
        LocalDateTime endTime,
        LocalDateTime createdAt) {
}
