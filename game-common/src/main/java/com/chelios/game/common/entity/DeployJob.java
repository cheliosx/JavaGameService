package com.chelios.game.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 发布任务，由 admin-server 创建，deploy-worker 轮询并执行 Ansible。
 */
@Data
@TableName("t_deploy_job")
public class DeployJob {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long targetId;

    private Long releaseId;

    private String service;

    /** DEPLOY 或 ROLLBACK。 */
    private String jobAction;

    private String healthUrl;

    /** PENDING / RUNNING / SUCCESS / FAILED。 */
    private String status;

    private String message;

    private String logPath;

    private String workerId;

    private Long createdBy;

    private LocalDateTime createdAt;

    private LocalDateTime startedAt;

    private LocalDateTime finishedAt;
}
