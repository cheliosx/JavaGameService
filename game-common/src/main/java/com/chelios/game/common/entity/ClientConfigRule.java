package com.chelios.game.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 客户端启动配置规则。scope 为逗号分隔值，* 表示全部。
 */
@Data
@TableName("t_client_config_rule")
public class ClientConfigRule {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String channelScope;

    private String platformScope;

    private String promoScope;

    private String serverDomain;

    /** JSON 对象字符串，响应时解析为 Map。 */
    private String configJson;

    private Integer priority;

    /** 1 上线 0 下线。 */
    private Integer status;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
