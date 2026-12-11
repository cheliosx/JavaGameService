# Cocos 客户端协议层

目录：`assets/scripts/net`

服务端根地址默认：

```ts
http://game.my-test.com
```

推送地址默认：

```ts
ws://game.my-test.com/ws
```

## 文件

```text
Types.ts              服务端 DTO 类型
HmacSha256.ts         SHA-256 / HMAC-SHA256 / 请求签名
HttpClient.ts         HTTP 封装、ApiResult 解包、签名请求头
PushSocket.ts         WebSocket 推送、心跳、断线重连
GameClient.ts         登录服 + 游戏服 + 推送服完整客户端
ClientProtocolDemo.ts Cocos 联调组件示例
```

## 使用

在 Cocos 场景节点挂载 `ClientProtocolDemo`，或直接创建客户端：

```ts
import { GameClient } from './net/GameClient';

const client = new GameClient('http://game.my-test.com', 'ws://game.my-test.com/ws');

const config = await client.getClientConfig({
  channel: 'password',
  platform: 'web',
  appVersion: '1.0.0',
  deviceId: 'device-001'
});

const servers = await client.getServers('password');
const announcements = await client.getAnnouncements('password');

await client.loginPassword({ username: 'demo', password: '123456' });
const roles = await client.listRoles();
await client.enterGame(roles[0].id);

client.connectPush().onPush((message) => {
  console.log('push:', message.type, message.content, message.data);
});
```

## 已实现协议

### 登录服

- `POST /api/client/config`
- `GET /api/meta/channels`
- `GET /api/meta/health`
- `GET /api/servers?channel=`
- `GET /api/announcements?channel=&limit=`
- `POST /api/auth/register`
- `POST /api/auth/login/password`
- `POST /api/auth/login/wechat`
- `POST /api/auth/login/douyin`
- `POST /api/auth/login/google`
- `POST /api/auth/login/ios`
- `POST /api/auth/login/third/{channel}`
- `GET /api/auth/me` 签名
- `POST /api/auth/refresh` 签名
- `POST /api/auth/logout` 签名

### 游戏服

- `GET /api/game/health`
- `GET /api/game/role/ping` 签名
- `POST /api/game/role/create` 签名
- `GET /api/game/role/list` 签名
- `GET /api/game/role/{roleId}` 签名
- `POST /api/game/role/login` 签名
- `POST /api/game/role/logout` 签名
- `GET /api/game/role/unread-mail-count` 签名
- `GET /api/game/mail/list` 签名
- `POST /api/game/mail/{mailId}/read` 签名
- `POST /api/game/push/world-chat` 签名
- `POST /api/game/push/private-chat` 签名

### 推送服

- `ws://game.my-test.com/ws?token=pushToken`
- 接收 `connected`
- 接收 `push`，类型：
  - `WORLD_CHAT`
  - `PRIVATE_CHAT`
  - `MAIL`
  - `SYSTEM`
  - `ANNOUNCEMENT`
- 发送文本 `ping`，接收 `pong`
- 断线自动重连；`4001` 表示 token 无效，不重连

## 签名

需要登录态的请求自动添加：

```text
X-Access-Id
X-Timestamp
X-Nonce
X-Sign
```

签名规则：

```text
canonical = METHOD + "\n" + pathWithQuery + "\n" + accessId + "\n" + timestamp + "\n" + nonce
sign = hex(HMAC-SHA256(secret, canonical))
```

`HmacSha256.ts` 已用标准向量验证，未依赖 Node crypto，Cocos Web 和原生平台都可用。

登录成功返回的 `accessId` / `secret` 会保存到 `sys.localStorage`。生产环境若使用原生包，建议替换为 Keychain / Keystore 等安全存储。

## 注意事项

- 设备时间误差必须在服务端允许的 5 分钟内。
- `refresh` 会轮换 `accessId` / `secret`，客户端已自动更新本地登录态。
- 游戏服 `PUSH_WS_URL` 必须配置为 `ws://game.my-test.com/ws`，否则角色登录返回的推送地址仍是内网地址。
- Cocos 编辑器预览的 Origin 通常是 `http://localhost:7456`，Nginx 已配置 CORS。
- 若使用 HTTPS 页面，必须改用 `https://game.my-test.com` 和 `wss://game.my-test.com/ws`。
- 新增脚本后，在 Cocos Creator 中执行资源刷新，Meta 文件由编辑器生成。
