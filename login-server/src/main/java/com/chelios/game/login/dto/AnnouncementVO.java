package com.chelios.game.login.dto;

import java.time.LocalDateTime;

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
