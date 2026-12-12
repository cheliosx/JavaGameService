---
description: "协议层（assets/scripts/net）开发规则：分层职责、签名与响应解包、业务错误码、会话存储键、推送与重连语义。修改 net 目录或新增接口时必读。"
applyTo: "assets/scripts/net/**"
---

# 协议层规则

## 分层职责（不要越层）

| 文件 | 只做这些 |
| --- | --- |
| `Types.ts` | 服务端 DTO 与联合类型，字段名与 Java/Jackson 保持一致，不做字段重映射 |
| `HmacSha256.ts` | 纯算法与签名串拼装，不依赖平台 API |
| `HttpClient.ts` | 传输、签名头、query 拼装、`ApiEnvelope` 解包、`ApiError` |
| `GameClient.ts` | 业务聚合（登录服/游戏服/推送服）、会话持久化、推送地址归一化 |
| `PushSocket.ts` | WS 连接、心跳、重连、单槽回调 |
| `ClientContext.ts` | 跨场景共享 client/入口上下文/账号历史 |
| `ClientProtocolDemo.ts` | 手动联调组件，不挂载到场景 |

- 不要绕过 `HttpClient` 直接 `fetch`/XHR；不要在场景层拼签名或解析 envelope。
- 不要引入 Node/平台专属 API（`crypto`、`Buffer`、`require`）。WebSocket、加密等能力用既有的 `(globalThis as any)` 兼容写法。

## 新增一个接口的最小流程

1. `Types.ts` 增加请求/响应 DTO（可空的用可选字段，命名与服务端一致）。
2. `GameClient` 增加方法；需登录态的请求走签名入口，路径写在同一处，便于审计。
3. 更新 `assets/scripts/net/README.md` 的端点列表——当前文档仍有已废弃的第三方登录路径残留，以代码为准，改代码时顺手修正文档。
4. 需要新传输语义时才动 `HttpClient`；只是新端点不要改它。

## 签名与请求头

- 头：`X-Access-Id`、`X-Timestamp`、`X-Nonce`、`X-Sign`，以及 `Accept: application/json`；有 body 时 `Content-Type: application/json;charset=UTF-8`。
- 规范串：`METHOD\npathWithQuery\naccessId\ntimestamp\nnonce`，签名为 `hex(HMAC-SHA256(secret, canonical))`。
- **query 顺序与编码必须与服务端一致**，路径与参数不要二次排序或重复编码。
- 时间戳超出服务端允许窗口（约 5 分钟）会验签失败；不要缓存签名结果重复使用。

## 响应与错误

- 统一 `ApiEnvelope { code, message, data }`；`code !== 0` 抛 `ApiError(code, message)`。
- 非 2xx 响应时 `ApiError.code` 取 HTTP 状态码。
- 已知业务码：`40100` 未登录、`40005` 角色名重复、`50000` 网络/解析错误。
- **不要吞掉 `ApiError`**：让场景层决定提示文案；网络层不做 UI、不写死面向用户的文案。
- 日志与错误信息中不得输出密码、`secret`、`accessId`、`pushToken`。

## 会话与存储

- `sys.localStorage` 键固定为 `chelios.client.session`、`chelios.client.activeRole`、`chelios.client.accounts`（账号历史最多 4 条，只存账号不存密码）。
- `expiresAt <= 0` 视为不过期；`refresh` 会轮换 `accessId`/`secret`，刷新后必须回写存储。
- 退出必须成对执行：先 `logoutRole()` 再 `logout()`，并断开推送；只清其中一半会留下悬空 activeRole。

## 推送

- URL 形如 `ws://host/ws?token=<pushToken>`；缺少 `token=` 时必须自动补上。
- 服务端下发 `127.0.0.1` / `localhost` 的 pushUrl 会被替换为配置的 push 基地址——本地联调依赖这个归一化，不要删。
- 心跳：每 30s 发纯文本 `ping`，收 `pong` 忽略；`connected` 重置重连计数。
- 重连延迟 `min(10000, 1000 * attempts)`，最多 10 次；close code `4001` 表示 token 无效，**不重连**。
- `onPush` / `onState` 是单槽赋值，不是事件总线；新增订阅方会顶掉前一个，改动前先确认调用点。

## 修改后的自检

- 类型：新增字段是否在 DTO、方法参数、场景调用三处一致。
- 行为：`hasSession()` / `enterGame()` / `connectPush()` 的调用顺序是否仍成立。
- 文档：`assets/scripts/net/README.md` 与端点/错误码是否同步。
- 安全：无硬编码密钥、无调试账号残留、无敏感字段日志。