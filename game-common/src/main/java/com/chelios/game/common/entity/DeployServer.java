package com.chelios.game.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 发布目标服务器，SSH 凭据只保存密钥文件名，密钥实际存放在 deploy-worker 的密钥目录。
 */
@Data
@TableName("t_deploy_server")
public class DeployServer {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String host;

    private Integer sshPort;

    private String deployUser;

    private String sshKeyName;

    /** login,game,push 逗号分隔。 */
    private String services;

    private String workDir;

    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
