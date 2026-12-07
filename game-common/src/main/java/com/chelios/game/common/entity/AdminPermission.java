package com.chelios.game.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 权限点，code 与后端 @RequirePermission、前端菜单共用。
 */
@Data
@TableName("t_admin_permission")
public class AdminPermission {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String code;

    private String name;

    private String module;

    private Integer sortOrder;
}
