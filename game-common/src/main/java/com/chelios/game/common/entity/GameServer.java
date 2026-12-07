package com.chelios.game.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 游戏区服。channel_scope 为逗号分隔的渠道 code，* 表示全渠道可见。
 */
@Data
@TableName("t_game_server")
public class GameServer {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String host;

    private Integer port;

    private String channelScope;

    private Integer status;

    private Integer sortOrder;

    private Boolean recommended;

    private String icon;

    private String description;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
