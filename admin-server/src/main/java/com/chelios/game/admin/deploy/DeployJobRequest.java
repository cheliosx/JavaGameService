package com.chelios.game.admin.deploy;

import lombok.Data;

/**
 * 创建发布任务请求。
 */
@Data
public class DeployJobRequest {

    private Long targetId;

    private Long releaseId;

    private String service;

    /** DEPLOY 或 ROLLBACK。 */
    private String jobAction = "DEPLOY";

    private String healthUrl;
}
