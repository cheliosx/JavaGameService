package com.chelios.game.admin.dto;

import com.chelios.game.common.entity.AdminUser;

import java.util.List;

/**
 * 后台管理员视图对象，聚合账号信息、角色 ID 与角色名称。
 */
public record AdminUserVO(AdminUser user, List<Long> roleIds, List<String> roleNames) {
}
