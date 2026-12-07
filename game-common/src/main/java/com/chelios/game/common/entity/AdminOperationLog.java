package com.chelios.game.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 后台操作审计日志实体，记录操作人、模块、动作、请求参数与来源 IP。
 */
@Data
@TableName("t_admin_operation_log")
public class AdminOperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long adminUserId;

    private String username;

    private String module;

    private String action;

    private String detail;

    private String ip;

    private LocalDateTime createdAt;
}
