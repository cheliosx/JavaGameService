-- =====================================================================
-- 初始化数据：RBAC 角色/权限、区服、公告
-- 管理员账号由 admin-server 启动时使用 BCrypt 创建（admin / Admin@123）
-- =====================================================================

INSERT INTO t_admin_role (id, code, name, description) VALUES
    (1, 'SUPER_ADMIN', '超级管理员', '拥有全部权限'),
    (2, 'PLANNER', '策划', '公告编写、区服查看、玩家数据查看'),
    (3, 'OPERATOR', '运营', '公告、区服、账号、推送与日志'),
    (4, 'CS', '客服', '账号与玩家查询、邮件补偿')
ON DUPLICATE KEY UPDATE name = VALUES(name), description = VALUES(description);

INSERT INTO t_admin_permission (id, code, name, module, sort_order) VALUES
    (1,  'dashboard:view',      '查看仪表盘',   'dashboard',    1),
    (2,  'announcement:view',   '查看公告',     'announcement', 2),
    (3,  'announcement:create', '新建公告',     'announcement', 3),
    (4,  'announcement:update', '编辑公告',     'announcement', 4),
    (5,  'announcement:delete', '删除公告',     'announcement', 5),
    (6,  'server:view',         '查看区服',     'server',       6),
    (7,  'server:create',       '新建区服',     'server',       7),
    (8,  'server:update',       '编辑区服',     'server',       8),
    (9,  'server:delete',       '删除区服',     'server',       9),
    (10, 'account:view',        '查看账号',     'account',      10),
    (11, 'account:update',      '封禁/解封账号', 'account',      11),
    (12, 'player:view',         '查看角色',     'player',       12),
    (13, 'player:update',       '修改角色数据', 'player',       13),
    (14, 'admin:user:view',     '查看管理员',   'admin',        14),
    (15, 'admin:user:create',   '新建管理员',   'admin',        15),
    (16, 'admin:user:update',   '编辑管理员',   'admin',        16),
    (17, 'admin:user:delete',   '删除管理员',   'admin',        17),
    (18, 'admin:role:view',     '查看角色权限', 'admin',        18),
    (19, 'admin:role:update',   '配置角色权限', 'admin',        19),
    (20, 'push:send',           '发送推送',     'push',         20),
    (21, 'mail:send',           '发送邮件',     'mail',         21),
    (22, 'log:view',            '查看操作日志', 'log',          22)
ON DUPLICATE KEY UPDATE name = VALUES(name), module = VALUES(module), sort_order = VALUES(sort_order);

INSERT IGNORE INTO t_admin_role_permission (role_id, permission_id) VALUES
    (1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10),
    (1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16), (1, 17), (1, 18), (1, 19),
    (1, 20), (1, 21), (1, 22),

    (2, 1), (2, 2), (2, 3), (2, 4), (2, 6), (2, 12),

    (3, 1), (3, 2), (3, 3), (3, 4), (3, 5), (3, 6), (3, 7), (3, 8),
    (3, 10), (3, 11), (3, 12), (3, 13), (3, 20), (3, 21), (3, 22),

    (4, 1), (4, 2), (4, 10), (4, 12), (4, 21);

INSERT INTO t_game_server (id, name, host, port, channel_scope, status, sort_order, recommended, icon, description) VALUES
    (1, '一区·初心', '127.0.0.1', 8082, '*', 1, 1, 1, '', '新服推荐，休闲玩法全开放'),
    (2, '二区·远征', '127.0.0.1', 8082, '*', 1, 2, 0, '', ''),
    (3, '抖音专服', '127.0.0.1', 8082, 'douyin_mini', 1, 3, 0, '', '仅抖音渠道可见'),
    (4, '微信专服', '127.0.0.1', 8082, 'wechat_mini', 1, 4, 0, '', '仅微信渠道可见')
ON DUPLICATE KEY UPDATE name = VALUES(name), channel_scope = VALUES(channel_scope);

INSERT INTO t_announcement (id, title, content, type, channel_scope, status, priority, start_time, end_time) VALUES
    (1, '欢迎来到休闲游戏世界',
        '登录即送新手礼包，创建角色后可在邮件中领取奖励。祝您游戏愉快！',
        1, '*', 1, 100, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY)),
    (2, '微信渠道专属活动',
        '微信小游戏玩家创建角色可获得限定头像框，活动期间累计登录 3 天再送 500 钻石。',
        2, 'wechat_mini', 1, 90, NOW(), DATE_ADD(NOW(), INTERVAL 15 DAY)),
    (3, '抖音渠道专属活动',
        '抖音小游戏玩家首次分享游戏可获得 300 钻石，每日分享再得金币奖励。',
        2, 'douyin_mini', 1, 90, NOW(), DATE_ADD(NOW(), INTERVAL 15 DAY))
ON DUPLICATE KEY UPDATE title = VALUES(title), content = VALUES(content);
