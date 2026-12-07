package com.chelios.game.admin.controller;

import com.chelios.game.admin.dto.AnnouncementRequest;
import com.chelios.game.admin.security.OpLog;
import com.chelios.game.admin.security.RequirePermission;
import com.chelios.game.admin.service.AnnouncementAdminService;
import com.chelios.game.common.api.ApiResult;
import com.chelios.game.common.api.PageResult;
import com.chelios.game.common.entity.Announcement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 公告管理接口，提供公告分页、新建、编辑、上下线与删除。
 */
@RestController
@RequestMapping("/api/admin/announcements")
@RequiredArgsConstructor
public class AnnouncementAdminController {

    private final AnnouncementAdminService announcementAdminService;

    @GetMapping
    @RequirePermission("announcement:view")
    public ApiResult<PageResult<Announcement>> page(@RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "20") int size,
                                                    @RequestParam(required = false) String keyword,
                                                    @RequestParam(required = false) Integer status,
                                                    @RequestParam(required = false) Integer type,
                                                    @RequestParam(required = false) String channel) {
        return ApiResult.ok(announcementAdminService.page(page, size, keyword, status, type, channel));
    }

    @PostMapping
    @RequirePermission("announcement:create")
    @OpLog(module = "公告", action = "新建公告")
    public ApiResult<Announcement> create(@Valid @RequestBody AnnouncementRequest request) {
        return ApiResult.ok(announcementAdminService.create(request));
    }

    @PutMapping("/{id}")
    @RequirePermission("announcement:update")
    @OpLog(module = "公告", action = "编辑公告")
    public ApiResult<Void> update(@PathVariable long id,
                                  @Valid @RequestBody AnnouncementRequest request) {
        announcementAdminService.update(id, request);
        return ApiResult.ok();
    }

    @PostMapping("/{id}/status")
    @RequirePermission("announcement:update")
    @OpLog(module = "公告", action = "上下线公告")
    public ApiResult<Void> updateStatus(@PathVariable long id, @RequestParam int status) {
        announcementAdminService.updateStatus(id, status);
        return ApiResult.ok();
    }

    @DeleteMapping("/{id}")
    @RequirePermission("announcement:delete")
    @OpLog(module = "公告", action = "删除公告")
    public ApiResult<Void> delete(@PathVariable long id) {
        announcementAdminService.delete(id);
        return ApiResult.ok();
    }
}
