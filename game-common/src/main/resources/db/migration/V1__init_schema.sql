-- =====================================================================
-- 休闲游戏平台基础表结构（MySQL 8.x / utf8mb4）
-- 由登录服或后台初始化向导通过 Flyway 自动执行
-- =====================================================================

CREATE TABLE IF NOT EXISTS t_account (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '账号ID',
    channel       VARCHAR(32)  NOT NULL COMMENT '渠道 code',
    external_id   VARCHAR(128) NOT NULL COMMENT '渠道用户唯一标识；密码登录时为用户名',
    union_id      VARCHAR(128) NULL COMMENT '渠道 unionId',
    username      VARCHAR(64)  NULL COMMENT '密码登录用户名',
    password_hash VARCHAR(100) NULL COMMENT 'BCrypt 密码散列',
    nickname      VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '昵称',
    avatar        VARCHAR(512) NOT NULL DEFAULT '' COMMENT '头像',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '0 禁用 1 正常 2 封禁',
    register_ip   VARCHAR(64)  NOT NULL DEFAULT '',
    last_login_ip VARCHAR(64)  NOT NULL DEFAULT '',
    last_login_at DATETIME     NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_channel_external (channel, external_id),
    UNIQUE KEY uk_username (username),
    KEY idx_status (status),
    KEY idx_created_at (created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '玩家账号';

CREATE TABLE IF NOT EXISTS t_game_server (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    name          VARCHAR(64)  NOT NULL COMMENT '区服名',
    host          VARCHAR(128) NOT NULL DEFAULT '127.0.0.1' COMMENT '游戏服地址',
    port          INT          NOT NULL DEFAULT 8082,
    channel_scope VARCHAR(255) NOT NULL DEFAULT '*' COMMENT '可见渠道，逗号分隔，* 为全渠道',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '0 维护 1 开放',
    sort_order    INT          NOT NULL DEFAULT 0,
    recommended   TINYINT      NOT NULL DEFAULT 0,
    icon          VARCHAR(512) NOT NULL DEFAULT '',
    description   VARCHAR(512) NOT NULL DEFAULT '',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_status_sort (status, sort_order)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '游戏区服';

CREATE TABLE IF NOT EXISTS t_announcement (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    title         VARCHAR(128) NOT NULL,
    content       TEXT         NOT NULL,
    type          TINYINT      NOT NULL DEFAULT 1 COMMENT '1 公告 2 活动 3 维护',
    channel_scope VARCHAR(255) NOT NULL DEFAULT '*' COMMENT '可见渠道，逗号分隔，* 为全渠道',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '0 下线 1 上线',
    priority      INT          NOT NULL DEFAULT 0 COMMENT '越大越靠前',
    start_time    DATETIME     NULL,
    end_time      DATETIME     NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_status_time (status, start_time, end_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '游戏公告';

CREATE TABLE IF NOT EXISTS t_player_role (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    account_id    BIGINT      NOT NULL,
    server_id     BIGINT      NOT NULL,
    name          VARCHAR(32) NOT NULL,
    level         INT         NOT NULL DEFAULT 1,
    exp           BIGINT      NOT NULL DEFAULT 0,
    gold          BIGINT      NOT NULL DEFAULT 0,
    diamond       BIGINT      NOT NULL DEFAULT 0,
    avatar        VARCHAR(512) NOT NULL DEFAULT '',
    status        TINYINT     NOT NULL DEFAULT 1 COMMENT '0 禁用 1 正常',
    created_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login_at DATETIME    NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_server_name (server_id, name),
    UNIQUE KEY uk_account_server (account_id, server_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '玩家角色';

CREATE TABLE IF NOT EXISTS t_player_mail (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    account_id BIGINT       NOT NULL COMMENT '收件账号',
    server_id  BIGINT       NULL,
    title      VARCHAR(128) NOT NULL,
    content    TEXT         NOT NULL,
    mail_type  VARCHAR(32)  NOT NULL DEFAULT 'SYSTEM',
    status     TINYINT      NOT NULL DEFAULT 0 COMMENT '0 未读 1 已读',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at    DATETIME     NULL,
    PRIMARY KEY (id),
    KEY idx_account_status (account_id, status),
    KEY idx_created_at (created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '玩家邮件';

CREATE TABLE IF NOT EXISTS t_admin_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    username      VARCHAR(64)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    real_name     VARCHAR(64)  NOT NULL DEFAULT '',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '0 禁用 1 正常',
    last_login_at DATETIME     NULL,
    last_login_ip VARCHAR(64)  NOT NULL DEFAULT '',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '后台管理员';

CREATE TABLE IF NOT EXISTS t_admin_role (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    code        VARCHAR(32) NOT NULL,
    name        VARCHAR(64) NOT NULL,
    description VARCHAR(255) NOT NULL DEFAULT '',
    created_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '后台角色';

CREATE TABLE IF NOT EXISTS t_admin_permission (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    code       VARCHAR(64) NOT NULL,
    name       VARCHAR(64) NOT NULL,
    module     VARCHAR(32) NOT NULL,
    sort_order INT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '后台权限点';

CREATE TABLE IF NOT EXISTS t_admin_user_role (
    admin_user_id BIGINT NOT NULL,
    role_id       BIGINT NOT NULL,
    PRIMARY KEY (admin_user_id, role_id),
    KEY idx_role (role_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '管理员-角色';

CREATE TABLE IF NOT EXISTS t_admin_role_permission (
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    KEY idx_permission (permission_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '角色-权限';

CREATE TABLE IF NOT EXISTS t_admin_operation_log (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    admin_user_id BIGINT      NULL,
    username     VARCHAR(64)  NOT NULL DEFAULT '',
    module       VARCHAR(32)  NOT NULL DEFAULT '',
    action       VARCHAR(128) NOT NULL DEFAULT '',
    detail       VARCHAR(2000) NOT NULL DEFAULT '',
    ip           VARCHAR(64)  NOT NULL DEFAULT '',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_admin (admin_user_id),
    KEY idx_created_at (created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '后台操作日志';

CREATE TABLE IF NOT EXISTS t_login_log (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    account_id BIGINT       NULL,
    channel    VARCHAR(32)  NOT NULL DEFAULT '',
    ip         VARCHAR(64)  NOT NULL DEFAULT '',
    user_agent VARCHAR(255) NOT NULL DEFAULT '',
    success    TINYINT      NOT NULL DEFAULT 0,
    reason     VARCHAR(255) NOT NULL DEFAULT '',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_account (account_id),
    KEY idx_created_at (created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '登录日志';
