package com.chelios.game.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 可部署的 jar 制品，制品存放在对象存储或制品仓库，由目标服务器直接下载。
 */
@Data
@TableName("t_deploy_release")
public class DeployRelease {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String service;

    private String version;

    private String artifactUrl;

    private String sha256;

    private String description;

    private Long createdBy;

    private LocalDateTime createdAt;
}
