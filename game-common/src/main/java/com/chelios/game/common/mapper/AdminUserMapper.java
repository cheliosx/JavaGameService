package com.chelios.game.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chelios.game.common.entity.AdminUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 后台管理员表 {@code t_admin_user} 的 Mapper，提供管理员 CRUD、按用户名查询及角色与权限聚合查询。
 */
@Mapper
public interface AdminUserMapper extends BaseMapper<AdminUser> {

    @Select("select * from t_admin_user where username = #{username} limit 1")
    AdminUser selectByUsername(@Param("username") String username);

    @Select("select role_id from t_admin_user_role where admin_user_id = #{userId}")
    List<Long> selectRoleIds(@Param("userId") long userId);

    @Select("""
            select r.* from t_admin_role r
            join t_admin_user_role ur on ur.role_id = r.id
            where ur.admin_user_id = #{userId}
            order by r.id
            """)
    List<com.chelios.game.common.entity.AdminRole> selectRoles(@Param("userId") long userId);

    @Select("""
            select distinct p.code from t_admin_permission p
            join t_admin_role_permission rp on rp.permission_id = p.id
            join t_admin_user_role ur on ur.role_id = rp.role_id
            where ur.admin_user_id = #{userId}
            order by p.code
            """)
    List<String> selectPermissionCodes(@Param("userId") long userId);
}
