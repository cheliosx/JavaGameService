# 休闲游戏服务器

面向休闲 / 小游戏后端的完整服务端工程，包含登录验证、游戏逻辑、实时推送和运营后台四部分，可直接构建运行。

- 登录服 / 游戏服：Spring Boot 3 + HTTP/2（h2c）
- 推送服：Netty WebSocket + Redis Stream
- 后台：Spring Boot + Vue 3 + Element Plus，构建产物内置在后台服务中
- 存储：MySQL 8 + Redis
- 缓存：Caffeine LRU，用户 / 角色默认缓存 7 天，容量与过期时间全部走配置

---

## 1. 架构与端口

```
              HTTP/2                         HTTP/2 + HMAC 签名
 客户端 ───────────────▶ 登录服(8081) ───────────────▶ 游戏服(8082)
   │                        │  accessId + secret              │
   │                        │                                 │ XADD push:stream
   │                        └────────── MySQL / Redis ────────┤
   │                                                          ▼
   └──── WebSocket(ws://host:8083/ws?token=...) ──▶ 推送服(8083) ◀── Redis Stream / PubSub
                                                          ▲
                                               Vue 后台(8084) ──▶ 运营配置 / 推送 / 邮件
```

| 模块 | 端口 | 说明 |
| --- | --- | --- |
| `login-server` | 8081 | 渠道登录、签发访问凭证、区服列表、公告、签名鉴权 |
| `game-server` | 8082 | 角色创建 / 列表 / 详情 / 进入游戏、邮件、世界频道、私聊 |
| `push-server` | 8083 | Netty WebSocket；8093 为 Spring Boot 管理端口（Actuator） |
| `admin-server` | 8084 | 运营后台 API，同时托管 `admin-web` 构建后的静态页面 |
| `game-common` | - | 公共协议、签名、缓存、实体、Mapper、推送模型 |
| `deploy-worker` | - | 独立 Ansible 发布执行器，轮询 `t_deploy_job` 并远程发布 jar |
| `admin-web` | 5173(dev) | Vue 3 + Element Plus 后台，`npm run build` 输出到 `admin-server/src/main/resources/static` |

默认数据库地址与账号（可用环境变量覆盖）：

```
MySQL  172.20.245.25:3306  库 chelios  用户 chelios  密码 123456
Redis  172.20.245.25:6379  密码 123456  DB 0
```

---

## 2. 快速启动

### 2.1 准备数据库

登录服使用 Flyway 自动建表和初始化数据，但要求数据库已存在：

```sql
CREATE DATABASE IF NOT EXISTS chelios DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

表结构与种子数据在 `game-common/src/main/resources/db/migration`：

- `V1__init_schema.sql`：账号、区服、公告、角色、邮件、后台 RBAC、日志等 12 张表；角色表包含 `(account_id, server_id)` 唯一索引
- `V2__seed_data.sql`：四个后台角色、22 个权限点、示例区服与公告
- `V3__deploy_console.sql`：发布服务器、发布版本、发布任务表，以及发布相关权限点
- `V4__client_config.sql`：客户端启动配置规则表与默认配置

### 2.2 构建

```bash
mvn clean package -DskipTests
```

如需运行测试：

```bash
mvn test
```

当前共 **144 项单元测试**，全部基于 JUnit 5 + Mockito + Spring Mock，不依赖 MySQL 或 Redis，可在干净环境直接运行：

| 模块 | 测试数 | 覆盖重点 |
| --- | --- | --- |
| `game-common` | 34 | HMAC 签名、请求过滤器、输入校验、渠道范围、凭证与推送模型 |
| `login-server` | 26 | 注册、密码登录、刷新、第三方渠道路由、登录限流、区服/公告 |
| `game-server` | 22 | 建角、一账号一区服一角色、角色登录、邮件、世界频道/私聊、账号封禁过滤 |
| `push-server` | 19 | 连接注册表、离线消息、推送投递、令牌鉴权、在线人数上报 |
| `admin-server` | 41 | 后台认证、管理员保护、公告上线、区服删除、推送白名单、角色权限、初始化向导、服务监控、发布管理 |
| `deploy-worker` | 2 | Ansible inventory/变量生成、发布输入校验 |


前端单独构建（后端首次启动前可先执行，后台页面才会内置）：

```bash
cd admin-web
npm install
npm run build
```

### 2.3 首次启动：后台初始化向导

首次部署不需要预先准备数据库表，按以下顺序启动：

```bash
java -jar admin-server/target/admin-server.jar
```

没有 `config/.initialized` 时，admin-server 自动进入 setup 模式：

1. 控制台会打印一次性初始化令牌
2. 浏览器打开 `http://127.0.0.1:8084/#/setup`
3. 填写管理员账号密码、MySQL、Redis、SMTP 告警邮箱和三个服务的健康检查地址
4. 可先测试 MySQL / Redis / 邮件连接
5. 提交后自动建库、执行 Flyway、创建管理员并写入 `config/bootstrap.yml`
6. 重启一次 admin-server，进入正常登录页

初始化配置包含数据库与 SMTP 密码，`config/` 已加入 `.gitignore`，请勿提交。

### 2.4 正常启动顺序

完成初始化后，可在后台“服务监控”页启动登录服、游戏服、推送服；也可以手动启动：

```bash
java -jar login-server/target/login-server.jar
java -jar game-server/target/game-server.jar
java -jar push-server/target/push-server.jar
java -jar admin-server/target/admin-server.jar
java -jar deploy-worker/target/deploy-worker.jar
```

登录服会比较快执行 Flyway；后台初始化时已经执行过迁移，重复启动不会重复建表。deploy-worker 需要 MySQL、Ansible 和目标机 SSH 密钥目录。

本地联调如需使用 `mock_` 开头的微信 / 抖音 code 直接登录：

```bash
java -jar login-server/target/login-server.jar --spring.profiles.active=dev
```

后台管理员账号由初始化向导创建。服务通过 systemd 或 deploy-worker 发布，后台负责健康监控与邮件告警。

健康检查：

```bash
curl http://127.0.0.1:8081/api/meta/health
curl http://127.0.0.1:8082/api/game/health
curl http://127.0.0.1:8093/actuator/health
curl http://127.0.0.1:8084/api/admin/meta/health
```

---

## 3. 配置说明

所有配置均可通过环境变量覆盖，核心项：

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `MYSQL_HOST` / `MYSQL_PORT` / `MYSQL_DB` | `172.20.245.25` / `3306` / `chelios` | MySQL |
| `MYSQL_USER` / `MYSQL_PASSWORD` | `chelios` / `123456` | MySQL 账号 |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` / `REDIS_DB` | `172.20.245.25` / `6379` / `123456` / `0` | Redis |
| `USER_CACHE_SIZE` / `USER_CACHE_TTL` | `100000` / `7d` | 用户 Caffeine 缓存 |
| `ROLE_CACHE_SIZE` / `ROLE_CACHE_TTL` | `200000` / `7d` | 角色 Caffeine 缓存 |
| `ACCESS_TOKEN_TTL` | `7d` | accessId + secret 有效期 |
| `PUSH_WS_URL` | `ws://127.0.0.1:8083/ws` | 角色登录返回给客户端的推送地址 |
| `ADMIN_JWT_SECRET` | 内置开发密钥 | 生产必须覆盖（至少 32 字节） |
| `ADMIN_DEFAULT_PASSWORD` | `Admin@123` | 旧版空库回退密码；初始化向导创建管理员时不使用 |
| `WECHAT_APP_ID` / `WECHAT_SECRET` | 空 | 微信小游戏登录 |
| `DOUYIN_APP_ID` / `DOUYIN_SECRET` | 空 | 抖音小游戏登录 |
| `GOOGLE_CLIENT_ID` / `APPLE_BUNDLE_ID` | 空 | 预留渠道 |

缓存使用 Caffeine，容量满时按 LRU 淘汰，示例：

```yaml
game:
  cache:
    record-stats: true
    user:
      maximum-size: 100000
      expire-after-write: 7d
    role:
      maximum-size: 200000
      expire-after-write: 7d
```

管理后台修改账号 / 角色后，会通过 Redis `cache:evict` 广播，登录服与游戏服立即清理本地缓存，7 天 TTL 不会导致封禁延迟生效。

---

## 4. 登录与签名协议

### 4.1 登录接口（登录服 8081）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/auth/register` | 账号密码注册（注册成功直接返回登录态） |
| POST | `/api/auth/login/password` | 账号密码登录 |
| POST | `/api/auth/login/wechat` | 微信小游戏登录，body `{code, nickname?, avatar?}` |
| POST | `/api/auth/login/douyin` | 抖音小游戏登录，body `{code, anonymousCode?, nickname?, avatar?}` |
| POST | `/api/auth/login/google` | Google 预留 |
| POST | `/api/auth/login/ios` | iOS / Apple 预留 |
| POST | `/api/auth/login/third/{channel}` | 通用第三方入口，新增渠道无需新增 Controller |
| GET | `/api/servers?channel=wechat_mini` | 按渠道筛选开放区服 |
| GET | `/api/announcements?channel=douyin_mini&limit=20` | 按渠道 + 生效时间筛选公告 |
| GET | `/api/meta/channels` | 渠道枚举 |
| GET | `/api/auth/me` | 需要签名，查询当前账号 |
| POST | `/api/auth/refresh` | 需要签名，轮换 accessId / secret |
| POST | `/api/auth/logout` | 需要签名，注销登录态 |
| POST | `/api/client/config` | 匿名获取客户端启动配置；body `{channel,platform,promoCode,promoChannel,appVersion,deviceId}`，返回 `{serverDomain,config}` |

客户端启动配置请求示例：

```json
{
  "channel": "douyin_mini",
  "platform": "android",
  "promoCode": "campaign_a",
  "promoChannel": "douyin_ad",
  "appVersion": "1.2.0",
  "deviceId": "device-xxx"
}
```

响应示例：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "serverDomain": "https://game.example.com",
    "config": {
      "customerServiceUrl": "https://game.example.com/support",
      "enableShare": true,
      "maxRetry": 3
    }
  }
}
```

`channel` / `platform` / `promoCode` / `promoChannel` 均可选；后台规则中 scopes 为 `*` 或英文逗号分隔值，优先级最高的匹配规则生效。

登录成功响应：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "accountId": "2",
    "accessId": "02d4d2c1a2e824cb486d21ceb8c11336",
    "secret": "BQLd6WoLptUK7Wl_XnsQc_lBg99i76O8w8pzraMHnFE",
    "channel": "password",
    "nickname": "端到端玩家",
    "avatar": "",
    "expiresAt": 1797219411697,
    "newUser": false
  }
}
```

`secret` 只返回一次，客户端必须安全保存。游戏服所有请求使用 `accessId` + `secret` 签名，不再传输 `secret`。

### 4.2 签名规则

请求头：

```
X-Access-Id: 登录返回的 accessId
X-Timestamp: 当前毫秒时间戳
X-Nonce:     8-64 位随机串
X-Sign:      HMAC-SHA256 十六进制小写
```

签名原文：

```
METHOD + "\n" + 请求路径(含查询串) + "\n" + accessId + "\n" + timestamp + "\n" + nonce
```

Node.js 示例：

```js
const crypto = require('crypto')

function signedHeaders(method, pathWithQuery, accessId, secret) {
  const timestamp = Date.now()
  const nonce = crypto.randomBytes(12).toString('hex')
  const canonical = `${method.toUpperCase()}\n${pathWithQuery}\n${accessId}\n${timestamp}\n${nonce}`
  const sign = crypto.createHmac('sha256', secret).update(canonical).digest('hex')
  return {
    'X-Access-Id': accessId,
    'X-Timestamp': String(timestamp),
    'X-Nonce': nonce,
    'X-Sign': sign
  }
}
```

服务端校验：时间戳误差默认 ±5 分钟；nonce 写入 Redis 10 分钟防重放；签名使用常量时间比较。

错误码：`40100` 缺少凭证、`40101` 登录过期、`40102` 签名错误、`40103` 时间偏差过大、`40104` 重放、`40300` 账号封禁。

---

## 5. 游戏服接口（8082）

除 `/api/game/health` 外全部需要签名头，并且统一校验账号状态。

| 方法 | 路径 | Body / 参数 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/game/role/create` | `{serverId, name, avatar?}` | 创建角色，角色名 2-12 位汉字/字母/数字/下划线 |
| GET | `/api/game/role/list?serverId=1` | - | 角色列表，不传 `serverId` 查全部 |
| GET | `/api/game/role/{roleId}` | - | 角色详情（校验归属） |
| POST | `/api/game/role/login` | `{roleId}` | 进入游戏，返回推送令牌与未读邮件数 |
| POST | `/api/game/role/logout` | `{pushToken}` | 注销推送令牌 |
| GET | `/api/game/role/ping` | - | 验证签名与账号状态 |
| GET | `/api/game/role/unread-mail-count` | - | 未读邮件数 |
| GET | `/api/game/mail/list?limit=50` | - | 邮件列表 |
| POST | `/api/game/mail/{mailId}/read` | - | 标记已读 |
| POST | `/api/game/push/world-chat` | `{roleId, content}` | 世界频道，2 秒发言冷却，全服广播 |
| POST | `/api/game/push/private-chat` | `{fromRoleId, targetRoleId, content}` | 私聊，目标离线则暂存 |

角色登录响应：

```json
{
  "role": { "id": 2, "name": "测试1719", "serverId": 1, "level": 1, "gold": 1000 },
  "pushToken": "oSFc0jmt-7NpWOY61OeHRV8khMm1jBg9",
  "pushUrl": "ws://127.0.0.1:8083/ws?token=oSFc0jmt-7NpWOY61OeHRV8khMm1jBg9",
  "pushExpiresAt": 1796657811792,
  "unreadMailCount": 1
}
```

业务规则：角色名区服内唯一、**每个账号在每个区服只能创建一个角色**（服务层校验 + 数据库唯一索引 `uk_account_server` 兜底）、新角色初始 1000 金币并收到新手邮件。

---

## 6. WebSocket 推送（8083）

### 6.1 连接

角色登录拿到 `pushToken` 后连接：

```
ws://host:8083/ws?token=<pushToken>
```

令牌有效期默认 12 小时，存于 Redis `push:token:{token}`。连接成功后服务端下发：

```json
{"cmd":"connected","data":{"accountId":"2","roleId":2,"serverId":1,"nickname":"测试1719"}}
```

下行推送：

```json
{
  "cmd": "push",
  "data": {
    "type": "WORLD_CHAT",
    "scope": "GLOBAL",
    "roleId": 2,
    "serverId": 1,
    "title": "世界频道",
    "content": "大家好",
    "data": { "roleName": "测试1719", "content": "大家好" },
    "createdAt": 1796614694633
  }
}
```

心跳：客户端可发送文本 `ping`，服务端回复 `{"cmd":"pong","timestamp":...}`；Netty 空闲 90 秒发送 Ping 帧，连续两次无响应断开。

### 6.2 投递语义

| scope | 在线 | 离线 |
| --- | --- | --- |
| `GLOBAL` | 广播给所有连接 | 不保存（世界聊天、活动广播） |
| `PRIVATE` | 按账号投递，多端多角色都能收到 | 暂存 Redis，上线连接后按顺序补发 |

离线队列：`push:offline:{accountId}`，最多保留 200 条、7 天，连接建立后自动补发并删除。

消息类型：`WORLD_CHAT`、`PRIVATE_CHAT`、`MAIL`、`SYSTEM`、`ANNOUNCEMENT`。

### 6.3 可靠性设计

- 游戏服 / 后台写入 Redis Stream `push:stream`，推送服消费组 `push-server` 消费并 ACK。
- 写 Stream 后向 `push:notify` 发 Pub/Sub 通知，推送服立即拉取，降低延迟。
- 推送服每 3 秒定时拉取作为兜底，Pub/Sub 通知丢失也不会漏消息。
- 推送服重启后未消费消息仍可从 Stream 中读取；当前按单实例部署，多实例需要额外的在线状态与消息路由设计。
- 在线人数每 10 秒写入 Redis `push:online:count`，供后台仪表盘展示。

---

## 7. 运营后台（8084）

首次启动通过初始化向导设置管理员账号，登录后可管理：

- 仪表盘：账号 / 角色 / 区服 / 公告 / 今日登录 / 在线人数
- 公告：按渠道、类型、时间窗配置，上线时全渠道公告会推送
- 区服：渠道可见范围、开放 / 维护、推荐、排序，已有角色禁止删除
- 账号：查询、详情、封禁 / 解封 / 禁用，封禁实时同步到游戏服
- 角色：查询、修改等级 / 经验 / 金币 / 钻石 / 状态，实时失效游戏服缓存
- 推送中心：全服推送、按账号定向推送
- 邮件：入库 + 推送，离线玩家上线补发
- 管理员：创建、编辑、禁用、重置密码、分配角色
- 角色权限：可视化配置权限点（超级管理员固定全部权限）
- 客户端配置：按渠道/平台/推广参数返回服务器域名和启动 K-V 配置
- 操作日志：登录、封禁、公告、推送、邮件等全量审计
- 发布管理：服务器/制品/发布任务管理，由 deploy-worker 通过 Ansible 远程发布
- 服务监控：登录服、游戏服、推送服健康检查与邮件告警

| 角色 | 权限范围 |
| --- | --- |
| 超级管理员 `SUPER_ADMIN` | 全部 27 个权限点 |
| 策划 `PLANNER` | 仪表盘、公告查看/新建/编辑、客户端配置、区服查看、角色查看 |
| 运营 `OPERATOR` | 公告全部、区服新建/编辑、账号与角色处理、推送、邮件、日志 |
| 客服 `CS` | 仪表盘、公告查看、账号查看、角色查看、发送邮件 |

权限点由 `t_admin_permission` 维护，接口用 `@RequirePermission` 声明，前端菜单按权限过滤。

### 发布管理与服务监控

初始化完成后，后台新增“发布管理”和“服务监控”：

- 发布管理：维护目标服务器、登记 jar 版本、创建发布/回滚任务
- `deploy-worker` 独立进程轮询 `t_deploy_job`，通过 Ansible 连接目标服务器
- 服务器凭据只保存 SSH 密钥文件名，真实密钥放在 worker 的 `DEPLOY_SSH_KEY_DIR`
- 制品由目标服务器从对象存储/制品仓库下载，并校验 SHA256
- Ansible 完成后重启 systemd 服务并检查健康接口，失败显示在任务详情
- 服务监控每 15 秒检查 `/api/meta/health`、`/api/game/health`、推送服 Actuator
- 连续失败达到阈值后发送告警邮件，恢复后发送恢复邮件

发布执行器、systemd、环境变量和 Ansible 模板位于 `deploy/`，详细交付步骤见 `deploy/README.md`。

---

## 8. 扩展登录渠道

以接入 Google 为例：

1. 在 `Channel` 枚举登记渠道 code（如已存在可直接使用）。
2. 实现 `ThirdPartyLoginProvider` 并标注 `@Component`，返回 `ThirdPartyUser(openId, unionId, nickname, avatar)`。
3. 在 `application.yml` 增加 appId / clientId 等配置。
4. 客户端调用 `POST /api/auth/login/third/google`，body `{code}`。

已有 `GoogleLoginProvider`、`AppleLoginProvider` 预留在 `login-server/.../provider` 下，填入 ID Token 校验逻辑即可上线，无需修改 Controller、AuthService。

---

## 9. 主要 Redis Key

| Key | 类型 | 说明 |
| --- | --- | --- |
| `auth:access:{accessId}` | String(JSON) | 登录态与 secret，TTL 7 天 |
| `auth:nonce:{accessId}:{nonce}` | String | 防重放，TTL 10 分钟 |
| `login:fail:{channel}:{account}` | String | 登录失败计数，默认 10 次 / 10 分钟 |
| `push:token:{token}` | String(JSON) | WebSocket 连接令牌，TTL 12 小时 |
| `push:stream` | Stream | 推送消息总线，保留 10 万条 |
| `push:notify` | Pub/Sub | 新消息唤醒通道 |
| `push:offline:{accountId}` | List | 离线消息，最多 200 条 |
| `push:online:count` | String | 在线人数，TTL 30 秒 |
| `cache:evict` | Pub/Sub | 后台修改账号/角色后的缓存失效广播 |
| `admin:token:blacklist:{jti}` | String | 后台退出登录后的令牌黑名单 |

---

## 10. 生产部署清单

1. **HTTP/2**：当前默认开启 h2c（明文 Upgrade），Java HttpClient 实测协商为 `HTTP_2`。公网部署建议启用 TLS，HTTP/2 在 TLS 下更稳定：
   ```yaml
   server:
     port: 8443
     ssl:
       enabled: true
       key-store: /etc/game/server.p12
       key-store-password: ${SSL_PASSWORD}
     http2:
       enabled: true
   ```
2. **关闭 mock 登录**：不要使用 `dev` profile；`game.login.mock-enabled` 保持 `false`。
3. **替换密钥**：`ADMIN_JWT_SECRET`、MySQL / Redis 密码、微信 / 抖音 appSecret 全部通过环境变量注入。
4. **首次登录后台立即修改 admin 密码**，并创建独立的策划 / 运营 / 客服账号，避免共用超管。
5. **反向代理**：Nginx 需开启 `proxy_http_version 1.1` 与 `Upgrade` 头转发 h2c / WebSocket；WebSocket 单独配置 `Upgrade: websocket`。
6. **多实例**：登录服、游戏服、后台服务无状态，可直接扩容；Caffeine 缓存通过 Redis 广播失效。推送服当前按单实例部署（连接注册表在进程内），需要多实例时应在前面做一致性哈希 / 粘性路由，或扩展 Redis 在线状态与消息路由；Redis Stream 消费组已具备继续演进的基础。
7. **日志**：服务日志写入 `logs/*.log`，Actuator 仅暴露 `health,info`。
8. **备份**：定期备份 `chelios` 库；Flyway 已执行过的脚本不要修改，新增变更请新建 `V4__xxx.sql`。

---

## 11. 已验证项

- 单元测试 144 项通过：覆盖签名/过滤器、登录编排、角色与邮件、推送投递、后台 RBAC、初始化向导、服务监控与管理规则
- 登录服：注册、密码登录、签名 `/api/auth/me`、HTTP/2 协商
- 渠道筛选：微信渠道不返回抖音专服；公告按渠道与时间过滤
- 游戏服：签名建角、角色列表、角色登录、世界频道、状态码 40300 全局封禁
- 推送服：连接鉴权、离线补发、全服广播、在线定向推送、断线重连补偿
- 后台：登录、RBAC 越权拦截（客服访问管理员接口返回 40302）、封禁/解封即时生效、审计日志、页面创建公告
