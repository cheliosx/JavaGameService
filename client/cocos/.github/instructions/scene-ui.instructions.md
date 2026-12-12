---
description: "场景与 UI 层规则（LoginScene/GameScene、UI 组件、.scene）：@property 注入约定、节点结构不变量、回调绑定、场景编辑与验证流程。"
applyTo: "assets/scripts/scenes/**,assets/scripts/ui/**,assets/scenes/**"
---

# 场景与 UI 规则

## 组件写法（统一模板）

```ts
import { _decorator, Component, Label } from 'cc';

const { ccclass, property } = _decorator;

@ccclass('Toast')
export class Toast extends Component {
    @property({ type: Label, tooltip: '中文说明' })
    public label: Label | null = null;
}
```

- `@ccclass` 名与类名、文件名一致；只用命名导出。
- 可空引用写 `X | null = null`；数组写 `@property({ type: [Node] })`。
- **禁止** `find` / `getChildByName` / 运行时 `new Node` 创建界面节点。
- 交互回调用 public 字段单槽传递（`onSelect`、`onSubmit`），不要另建事件总线。
- 显隐用 `this.node.active`；`Toast` 是唯一例外（根节点常驻，隐藏 `content`）。

## 场景控制器职责

- `onLoad()`：只取共享 client、写 `getEntryContext()`，不发起业务请求。
- `start()`：读历史数据、绑定子组件回调、首次健康检查；不要写轮询。
- 业务流写成 `async` 方法，用 `busy` 标志防重入；失败统一走本地 `errorText()` 转中文提示。
- 按钮入口方法（`onClickLogin` 等）由场景 `Button.clickEvents` 绑定，方法名即协议；重命名必须同步改场景绑定。

## 节点结构不变量（改前必查）

`Login.scene`（Canvas 下）：
- `FormPanel`：`AccountInput`、`PasswordInput`、`LoginButton`、`HistoryButton`、`RegisterButton`、`AccountDropdown`（`Row0`–`Row3`，每行含 `Label`）
- `Toast` → `ToastContent` → `ToastLabel`
- `AnnouncementDialog`（初始关闭）→ `Mask`、`Panel` → `Title`、`Divider`、`Content`、`CloseButton`
- `RegisterDialog`（初始关闭）→ `Mask`、`Panel` → `Title`、`UsernameInput`、`PasswordInput`、`ConfirmInput`、`ErrorLabel`、`SubmitButton`、`CancelButton`

`Game.scene`（Canvas 下）：
- `HeaderBar` → `Title`、`LogoutButton`
- `MarqueeBar` → `MarqueeClip`（`cc.Mask`）→ `MarqueeLabel`
- `RolePanel` → `PanelTitle`、`RoleLabel`、`StatusLabel`、`HintLabel`
- `Toast` → `ToastContent` → `ToastLabel`

约束：
- 弹窗组件挂在根节点上，靠 `this.node.active` 开关，初始必须为关闭。
- `AccountDropdown` 的行节点必须预置，按钮 `customEventData` 是行下标字符串。
- `Marquee` 依赖 `Label.Overflow.NONE` + `Mask` 裁剪 + 宽度估算，三件套缺一不可。

## 编辑与验证流程

1. 先查节点树，确认目标节点 path/uuid 与已有组件，避免重复添加同名组件。
2. 用场景工具编辑（加组件、改属性、调层级），不要手写 `.scene` JSON。
3. 改动涉及节点名/删除节点时，先全局搜索 `@property` 引用方（场景控制器），同一变更内全部改完。
4. 保存场景，再读回关键属性；视觉改动必须截图确认。
5. 报告时区分“已验证”（读回/截图/日志）与“未验证”（真机、网络、业务）。

## 布局

- 设计分辨率 750×1334；`Canvas` 位于 (375, 667)，`UITransform` 750×1334。
- 新 UI 用 `Widget` 做对齐，不要写死屏幕绝对坐标，也不要擅自加 SafeArea/适配脚本。
- 估算文本宽度可参考 `Marquee.estimateWidth()` 的 CJK/ASCII 系数，不要依赖浏览器测量 API。

## 发布前检查

- `LoginScene` 的默认账号/密码（TS 默认值与 `Login.scene` 序列化值各一份）必须清空。
- `baseUrl` / `pushUrl` 若是 HTTPS 部署，必须改为 `https` / `wss`，否则被混合内容拦截。
- 场景名与构建场景列表一致（`director.loadScene('Game'|'Login')`）。