package com.chelios.game.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 玩家邮件。后台发送后同时写入推送 Stream，在线即时收到，离线则上线补发。
 */
@Data
@TableName("t_player_mail")
public class PlayerMail {

    public static final int STATUS_UNREAD = 0;
    public static final int STATUS_READ = 1;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long accountId;

    private Long serverId;

    private String title;

    private String content;

    /** SYSTEM / REWARD / ACTIVITY。 */
    private String mailType;

    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime readAt;
}
