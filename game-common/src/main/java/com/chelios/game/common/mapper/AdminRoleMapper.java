package com.chelios.game.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chelios.game.common.entity.AdminRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 后台角色表 {@code t_admin_role} 的 Mapper，提供角色 CRUD 与按编码查询。
 */
@Mapper
public interface AdminRoleMapper extends BaseMapper<AdminRole> {
}
