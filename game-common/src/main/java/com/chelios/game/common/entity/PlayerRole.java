package com.chelios.game.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 玩家角色，同一区服下角色名唯一。
 */
@Data
@TableName("t_player_role")
public class PlayerRole {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long accountId;

    private Long serverId;

    private String name;

    private Integer level;

    private Long exp;

    private Long gold;

    private Long diamond;

    private String avatar;

    /** 1 正常 0 禁用。 */
    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime lastLoginAt;
}
