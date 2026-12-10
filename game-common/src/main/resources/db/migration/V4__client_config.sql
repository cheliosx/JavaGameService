-- =====================================================================
-- 客户端启动配置：按渠道、平台、推广参数匹配，返回服务器域名与 K-V 配置
-- =====================================================================

CREATE TABLE IF NOT EXISTS t_client_config_rule (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    name           VARCHAR(64)  NOT NULL COMMENT '规则名称',
    channel_scope  VARCHAR(255) NOT NULL DEFAULT '*' COMMENT '渠道范围，逗号分隔，* 为全部',
    platform_scope VARCHAR(255) NOT NULL DEFAULT '*' COMMENT '平台范围，如 android,ios,wechat，* 为全部',
    promo_scope    VARCHAR(255) NOT NULL DEFAULT '*' COMMENT '推广参数范围，逗号分隔，* 为全部',
    server_domain  VARCHAR(512) NOT NULL DEFAULT '' COMMENT '返回给客户端的服务器域名',
    config_json    TEXT         NOT NULL COMMENT '返回的 K-V 配置 JSON 对象',
    priority       INT          NOT NULL DEFAULT 0 COMMENT '越大越优先',
    status         TINYINT      NOT NULL DEFAULT 1 COMMENT '0 下线 1 上线',
    start_time     DATETIME     NULL,
    end_time       DATETIME     NULL,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_status_priority (status, priority)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '客户端配置规则';

INSERT INTO t_client_config_rule
    (name, channel_scope, platform_scope, promo_scope, server_domain, config_json, priority, status)
VALUES
    ('默认客户端配置', '*', '*', '*', 'https://game.example.com',
        '{"customerServiceUrl":"https://game.example.com/support","shareTitle":"Chelios Game","enableShare":true}',
        0, 1);

INSERT INTO t_admin_permission (id, code, name, module, sort_order) VALUES
    (26, 'clientconfig:view',   '查看客户端配置', 'clientconfig', 26),
    (27, 'clientconfig:update', '编辑客户端配置', 'clientconfig', 27)
ON DUPLICATE KEY UPDATE name = VALUES(name), module = VALUES(module), sort_order = VALUES(sort_order);

INSERT IGNORE INTO t_admin_role_permission (role_id, permission_id) VALUES
    (1, 26), (1, 27),
    (2, 26), (2, 27);
