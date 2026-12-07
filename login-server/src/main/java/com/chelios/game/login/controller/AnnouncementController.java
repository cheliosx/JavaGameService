package com.chelios.game.login.controller;

import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.channel.Channel;
import com.chelios.game.login.dto.AnnouncementVO;
import com.chelios.game.login.service.AnnouncementService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 登录服公告接口，按渠道与生效时间向客户端返回可见公告。
 */
@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @GetMapping
    public ApiResult<List<AnnouncementVO>> list(@RequestParam(defaultValue = "password") String channel,
                                                @RequestParam(defaultValue = "20") int limit) {
        return ApiResult.ok(announcementService.list(Channel.fromCode(channel), limit));
    }
}
