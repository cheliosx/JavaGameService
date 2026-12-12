# AGENTS.md

本文件面向在本工作区工作的 AI 编码代理，只记录“不容易自己发现、但做错了会返工”的事实与约定。

## 项目定位

- 本工作区是 PinK 中打开的 **Cocos 3.8.8 客户端**，纯 TypeScript，仅两个场景：`Login`、`Game`。
- Java 服务端在仓库根 `e:\JavaGameService`；**Git 仓库根不是本目录**，提交前注意路径。
- 没有 `scripts` 构建命令、没有 ESLint/Prettier、没有单测。根 `package.json` 只是编辑器工程描述。
- `tsconfig.json` 继承编辑器生成的 `temp/tsconfig.cocos.json`（`strict: false`），该文件缺失时先让编辑器生成，再跑 `tsc`。

## 运行与验证

| 目的 | 方式 |
| --- | --- |
| 预览 | PinK 编辑器预览，起始场景 `Login`，浏览器模式，预览端口 `7456` |
| 构建 | 编辑器构建面板，平台 `web-mobile`，产物 `build/web-mobile`，场景列表 `Login` + `Game` |
| 脚本检查 | 编辑器脚本诊断 / 控制台日志；无独立 lint 命令 |
| MCP 扩展自检 | 在 `extensions/funplay-cocos-mcp` 下执行 `npm run check`（`node --check` 全量语法）、`npm test`（`node --test`，当前无测试文件） |

## 架构地图

| 路径 | 职责 |
| --- | --- |
| `assets/scripts/net` | 协议层：`HttpClient`（传输 + 签名 + 解包）、`GameClient`（登录服/游戏服/推送聚合）、`PushSocket`（WS）、`ClientContext`（模块级单例）、`HmacSha256`、`Types`（服务端 DTO）、`ClientProtocolDemo`（手动联调，未挂场景） |
| `assets/scripts/scenes` | 场景控制器：`LoginScene`（登录/注册/历史账号/公告）、`GameScene`（进游戏/角色/推送/退出） |
| `assets/scripts/ui` | 纯视图组件：`Toast`、`AnnouncementDialog`、`RegisterDialog`、`AccountDropdown`、`Marquee` |
| `assets/scenes` | `Login.scene`、`Game.scene`，所有跨对象引用在编辑器内序列化为 `@property` |
| `extensions/funplay-cocos-mcp` | 嵌入编辑器的 MCP 服务（v0.7.9），工具清单见 [docs/TOOLS.md](extensions/funplay-cocos-mcp/docs/TOOLS.md) |

## 不可违反的约定

1. **场景引用只走 `@property` 注入。** 不要在运行时 `find` / `getChildByName` 找 UI，也不要动态 `new Node` 搭界面——现有 UI 全部是编辑器里的真实节点。
2. **不手改 `.scene` / `.prefab` / `.meta`。** 场景改动走“绑定场景 → 查询节点树 → 编辑组件 → 保存 → 截图验证”；`.meta` 的 uuid 由编辑器管理，新建脚本后会自动生成，禁止复制或伪造 meta。
3. **网络请求只经 `GameClient` / `HttpClient`。** 场景里不要直接 `fetch`/XHR，也不要自己拼签名。
4. **业务失败看 `ApiEnvelope.code`，不看 HTTP 状态。** 非 0 一律 `throw new ApiError`；场景层 `catch` 后转中文文案，用 Label/Toast 展示，不要用 `console` 当用户提示。
5. **新增/重命名/删除脚本或目录时确认同名 `.meta` 存在且未被篡改。** 删除被 `@property` 引用的节点会直接断链。
6. **场景切换按名字**：`director.loadScene('Game')` / `'Login'`，必须与构建场景列表完全一致。
7. **`PushSocket` 是单槽回调**（重复 `onPush`/`onState` 会覆盖前一个），没有多播；`GameClient` 通过 `getGameClient()` 取模块级单例。

## 代码风格

- 4 空格、单引号、分号、行宽约 120；显式写 `public` / `private`。
- 只用命名导出；`import` 先 `'cc'`，再相对路径。
- 标识符与协议字段用英文，注释、`tooltip`、UI 文案用中文。
- 异步统一 `async/await`；SDK 事件里 fire-and-forget 用 `void this.asyncFn()`。
- 常量 `UPPER_SNAKE_CASE`；协议状态用字符串联合类型（`PushType`），不用 `enum`。
- 空引用沿用既有写法：`private client: GameClient = null!;`。
- 分层纪律：网络层不读 `@property`、不弹 UI；场景层不处理协议细节。

## 高频陷阱

- `http://game.my-test.com` 与 `ws://game.my-test.com/ws` 同时硬编码在代码默认值和两个场景里；换地址要同时改 `GameClient` 默认值与 `Login.scene`（`Game.scene` 不初始化地址）。
- 默认测试账号/密码同时存在于 `LoginScene.ts` 默认值和 `Login.scene` 序列化值中，发布前必须清空。
- 签名串依赖 `METHOD\npathWithQuery\naccessId\ntimestamp\nnonce`，query 顺序或编码一变签名就失效；时间戳需在服务端 5 分钟窗口内。
- 服务端 HTTP 200 也可能业务失败：`40100` 未登录、`40005` 角色名重复、`50000` 网络/解析错误；非 2xx 时 `ApiError.code` 是 HTTP 状态码。
- 推送 token 失效会以 close code `4001` 断开且**不重连**，必须重新角色登录。
- `Toast` 根节点必须常驻 active，靠隐藏 `content` + `scheduleOnce` 计时；根节点 inactive 会让计时停摆。
- 弹窗组件挂在根节点上，初始状态必须为关闭，否则开局弹出。
- `AccountDropdown` 依赖编辑器预置的 `Row0`–`Row3`（每行含 `Label`），按钮 `customEventData` 必须是行下标字符串。
- `Marquee` 依赖 `MarqueeBar(UITransform)` → `MarqueeClip(cc.Mask)` → `MarqueeLabel(Label)` 结构。
- 设计分辨率 750×1334，`Canvas` 位于 (375, 667)；新增 UI 用 `Widget` 对齐，不要写死屏幕坐标。

## 场景/资源编辑纪律

- **先读后写**：先查节点树拿到 path / uuid，再改；改完读回属性并截图。
- 只改需求涉及的节点，保留既有层级、组件顺序与 `@property` 绑定；不要顺手重建整棵 UI。
- 结构性改动后显式保存场景，未读回验证前不要声称成功。
- 工具能力受当前暴露配置限制；缺失能力时如实说明，不要用猜测的替代调用假装完成。

## 详细规则与文档

- 协议层规则（签名、错误码、推送、存储键）：[net-protocol.instructions.md](.github/instructions/net-protocol.instructions.md)
- 场景与 UI 规则（组件约定、节点不变量、验证流程）：[scene-ui.instructions.md](.github/instructions/scene-ui.instructions.md)
- MCP 扩展开发规则：[mcp-extension.instructions.md](.github/instructions/mcp-extension.instructions.md)
- 场景/UI 接线步骤：[cocos-scene-wiring](.github/skills/cocos-scene-wiring/SKILL.md)
- 协议细节与端点表：[assets/scripts/net/README.md](assets/scripts/net/README.md)
- 编辑器 MCP 工作流与 UI 组合（既有技能）：`.codebuddy/skills/funplay-cocos-mcp-workflow/SKILL.md`、`.codebuddy/skills/funplay-cocos-ui-composition/SKILL.md`
- 扩展工作流文档：[docs/PROJECT_WORKFLOWS.md](extensions/funplay-cocos-mcp/docs/PROJECT_WORKFLOWS.md)