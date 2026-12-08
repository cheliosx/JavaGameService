-- =====================================================================
-- 发布控制台：服务器、发布版本、发布任务
-- =====================================================================

CREATE TABLE IF NOT EXISTS t_deploy_server (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    name         VARCHAR(64)  NOT NULL COMMENT '服务器显示名',
    host         VARCHAR(128) NOT NULL COMMENT 'SSH 地址',
    ssh_port     INT          NOT NULL DEFAULT 22,
    deploy_user  VARCHAR(64)  NOT NULL DEFAULT 'deploy',
    ssh_key_name VARCHAR(128) NOT NULL COMMENT 'deploy-worker 密钥目录下的文件名',
    services     VARCHAR(64)  NOT NULL DEFAULT 'login,game,push' COMMENT '可部署服务，逗号分隔',
    work_dir     VARCHAR(255) NOT NULL DEFAULT '/opt/chelios',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '0 禁用 1 启用',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_name (name),
    UNIQUE KEY uk_host (host)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '发布目标服务器';

CREATE TABLE IF NOT EXISTS t_deploy_release (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    service      VARCHAR(32)   NOT NULL COMMENT 'login/game/push',
    version      VARCHAR(64)   NOT NULL COMMENT '发布版本号',
    artifact_url VARCHAR(1024) NOT NULL COMMENT 'jar 下载地址，支持 OSS 预签名 URL',
    sha256       CHAR(64)      NOT NULL COMMENT 'jar SHA256',
    description  VARCHAR(255)  NOT NULL DEFAULT '',
    created_by   BIGINT        NULL,
    created_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_service_version (service, version),
    KEY idx_service (service)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '发布版本制品';

CREATE TABLE IF NOT EXISTS t_deploy_job (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    target_id  BIGINT       NOT NULL,
    release_id BIGINT       NOT NULL,
    service    VARCHAR(32)  NOT NULL,
    job_action VARCHAR(16)  NOT NULL DEFAULT 'DEPLOY' COMMENT 'DEPLOY/ROLLBACK',
    health_url VARCHAR(512) NOT NULL DEFAULT '',
    status     VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/RUNNING/SUCCESS/FAILED',
    message    TEXT         NOT NULL,
    log_path   VARCHAR(512) NOT NULL DEFAULT '',
    worker_id  VARCHAR(128) NOT NULL DEFAULT '',
    created_by BIGINT       NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    started_at DATETIME     NULL,
    finished_at DATETIME    NULL,
    PRIMARY KEY (id),
    KEY idx_status_created (status, created_at),
    KEY idx_target_service (target_id, service)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '发布任务';

INSERT INTO t_admin_permission (id, code, name, module, sort_order) VALUES
    (23, 'deploy:view',    '查看发布', 'deploy', 23),
    (24, 'deploy:manage',  '管理发布配置', 'deploy', 24),
    (25, 'deploy:execute', '执行发布', 'deploy', 25)
ON DUPLICATE KEY UPDATE name = VALUES(name), module = VALUES(module), sort_order = VALUES(sort_order);

INSERT IGNORE INTO t_admin_role_permission (role_id, permission_id) VALUES
    (1, 23), (1, 24), (1, 25),
    (3, 23);
