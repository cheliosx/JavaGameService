-- 一个账号在同一个区服只能拥有一个角色。
-- 若历史数据已经存在重复记录，请先人工清理后再执行本迁移，避免唯一索引创建失败。
ALTER TABLE t_player_role
    DROP INDEX idx_account_server,
    ADD UNIQUE KEY uk_account_server (account_id, server_id);
