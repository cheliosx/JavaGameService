# 分布式发布交付说明

## 组件

| 组件 | 位置 | 作用 |
| --- | --- | --- |
| login-server | 应用服务器 A | 登录、区服、公告，执行 Flyway |
| game-server | 应用服务器 B | 游戏逻辑 |
| push-server | 应用服务器 C | WebSocket 推送 |
| admin-server | 管理服务器 | 运营后台 + 发布控制台 + 健康监控 |
| deploy-worker | 管理服务器或独立发布机 | 轮询发布任务，执行 Ansible |
| MySQL / Redis | 云 RDS / 云 Redis | 私网访问 |

## 目录准备

目标服务器统一目录：

```text
/opt/chelios/
├── releases/
│   ├── 1.0.0/game-server.jar
│   └── 1.0.1/game-server.jar
├── current -> releases/1.0.1
├── env/game.env
└── logs/
```

systemd 单元统一命名：

```text
chelios-login
chelios-game
chelios-push
chelios-admin
```

模板位于 `deploy/systemd/`，`ExecStart` 固定读取 `/opt/chelios/current/{service}.jar`。

## 前置条件

- Java 21+
- deploy-worker 机器安装 `ansible-playbook`
- 目标机安装 Python 3、systemd
- 目标机创建 `deploy` 用户，工作目录归该用户所有
- deploy 用户配置受限 sudo：

```text
deploy ALL=(root) NOPASSWD: /bin/systemctl start chelios-*, \
                              /bin/systemctl stop chelios-*, \
                              /bin/systemctl restart chelios-*
```

- SSH 私钥放在 deploy-worker：

```text
/etc/chelios/keys/game-1.pem   # 仅 worker 用户可读
/etc/chelios/known_hosts
```

不要把私钥内容录入 admin 数据库。后台只保存 `sshKeyName`，例如 `game-1.pem`。

## 数据库与迁移

1. DBA 创建数据库和账号。
2. 启动 login-server，由 Flyway 执行 V1/V2/V3。
3. deploy-worker 使用同一个 MySQL。
4. 生产环境建议 admin-server 关闭 Flyway：

```bash
SPRING_FLYWAY_ENABLED=false
```

只保留登录服作为迁移执行者，避免多个进程同时迁移。

## 启动 deploy-worker

```bash
export MYSQL_HOST=10.0.2.10
export MYSQL_DB=chelios
export MYSQL_USER=chelios
export MYSQL_PASSWORD=change-me
export DEPLOY_SSH_KEY_DIR=/etc/chelios/keys
export DEPLOY_KNOWN_HOSTS=/etc/chelios/known_hosts
export DEPLOY_PLAYBOOK=/opt/chelios/deploy/ansible/deploy-service.yml

java -jar deploy-worker.jar
```

worker 每 5 秒领取一条 `PENDING` 任务，单 worker 默认串行执行。

## 后台操作流程

1. 打开“发布管理 → 服务器”，登记目标机：
   - SSH 地址、端口、部署用户
   - 密钥文件名
   - 可部署服务
   - 工作目录
2. 打开“发布版本”，登记：
   - 服务、版本号
   - jar 的 HTTPS 下载地址
   - SHA256
3. 打开“发布任务”，选择目标、服务、版本、健康检查地址，创建任务。
4. worker 执行：
   - 下载并校验 jar
   - 写入 `/opt/chelios/releases/{version}`
   - 切换 `current` 软链接
   - `systemctl restart chelios-{service}`
   - 轮询健康接口 30 次
5. 后台任务详情查看状态与最后 8KB 日志。

回滚：登记旧版本（或复用已有版本），创建 `ROLLBACK` 任务，选择旧版本即可。

## 健康监控

admin-server 的 `game.admin.control.*.health-url` 指向各服务内网地址：

```yaml
game:
  admin:
    control:
      login:
        health-url: http://10.0.1.11:8081/api/meta/health
      game:
        health-url: http://10.0.1.12:8082/api/game/health
      push:
        health-url: http://10.0.1.13:8093/actuator/health
```

admin 不再启动/停止任何进程，只负责监控和邮件告警。

## 发布顺序

推荐：

1. 备份数据库
2. 登录服完成 Flyway
3. deploy-worker 发布 login
4. 发布 game
5. 发布 push
6. 健康检查全部通过后放量

数据库结构变更必须保证新旧版本应用兼容；Flyway 不做自动回滚。

## 安全要求

- 禁止在 admin 保存 SSH 私钥或 root 密码
- 禁止对公网开放 22、3306、6379、8084
- deploy 用户禁止无限制 sudo
- SSH 主机指纹写入 known_hosts，worker 使用 `StrictHostKeyChecking=yes`
- 发布任务记录操作人、目标、版本、结果
- admin 仅 VPN/办公网访问，开启 MFA
