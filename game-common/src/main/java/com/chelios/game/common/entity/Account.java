package com.chelios.game.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 玩家账号。一个账号可绑定多个渠道来源，但 channel + external_id 唯一。
 */
@Data
@TableName("t_account")
public class Account {

    public static final int STATUS_DISABLED = 0;
    public static final int STATUS_NORMAL = 1;
    public static final int STATUS_BANNED = 2;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String channel;

    private String externalId;

    private String unionId;

    private String username;

    @JsonIgnore
    private String passwordHash;

    private String nickname;

    private String avatar;

    private Integer status;

    private String registerIp;

    private String lastLoginIp;

    private LocalDateTime lastLoginAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
