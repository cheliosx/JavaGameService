package com.chelios.game.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告。channel_scope 为逗号分隔的渠道 code，* 表示全渠道可见。
 */
@Data
@TableName("t_announcement")
public class Announcement {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String content;

    /** 1 公告 2 活动 3 维护。 */
    private Integer type;

    private String channelScope;

    /** 1 上线 0 下线。 */
    private Integer status;

    private Integer priority;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
