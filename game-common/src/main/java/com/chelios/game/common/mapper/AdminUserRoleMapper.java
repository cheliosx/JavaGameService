package com.chelios.game.common.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AdminUserRoleMapper {

    @Select("select role_id from t_admin_user_role where admin_user_id = #{userId}")
    List<Long> selectRoleIds(@Param("userId") long userId);

    @Insert("insert ignore into t_admin_user_role(admin_user_id, role_id) values(#{userId}, #{roleId})")
    int insert(@Param("userId") long userId, @Param("roleId") long roleId);

    @Delete("delete from t_admin_user_role where admin_user_id = #{userId}")
    int deleteByUserId(@Param("userId") long userId);

    @Select("select count(*) from t_admin_user_role where role_id = #{roleId}")
    long countByRoleId(@Param("roleId") long roleId);
}
