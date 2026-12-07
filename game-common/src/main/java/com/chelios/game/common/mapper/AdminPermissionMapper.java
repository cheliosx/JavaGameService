package com.chelios.game.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chelios.game.common.entity.AdminPermission;
import org.apache.ibatis.annotations.Mapper;

/**
 * 后台权限点表 {@code t_admin_permission} 的 Mapper，提供权限点 CRUD 与按模块排序查询。
 */
@Mapper
public interface AdminPermissionMapper extends BaseMapper<AdminPermission> {
}
