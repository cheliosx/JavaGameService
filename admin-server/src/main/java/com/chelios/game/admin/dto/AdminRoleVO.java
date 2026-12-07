package com.chelios.game.admin.dto;

import com.chelios.game.common.entity.AdminRole;

import java.util.List;

/**
 * 后台角色视图对象，聚合角色信息、权限点与关联管理员数量。
 */
public record AdminRoleVO(AdminRole role, List<Long> permissionIds, long userCount) {
}
