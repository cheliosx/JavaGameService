package com.chelios.game.common.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 角色-权限关联表 {@code t_admin_role_permission} 的 Mapper，维护角色与权限点的绑定关系。
 */
@Mapper
public interface AdminRolePermissionMapper {

    @Select("select permission_id from t_admin_role_permission where role_id = #{roleId}")
    List<Long> selectPermissionIds(@Param("roleId") long roleId);

    @Insert("insert ignore into t_admin_role_permission(role_id, permission_id) values(#{roleId}, #{permissionId})")
    int insert(@Param("roleId") long roleId, @Param("permissionId") long permissionId);

    @Delete("delete from t_admin_role_permission where role_id = #{roleId}")
    int deleteByRoleId(@Param("roleId") long roleId);
}
