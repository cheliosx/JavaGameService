package com.chelios.game.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 登录流水，便于排查渠道登录问题。
 */
@Data
@TableName("t_login_log")
public class LoginLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long accountId;

    private String channel;

    private String ip;

    private String userAgent;

    private Boolean success;

    private String reason;

    private LocalDateTime createdAt;
}
