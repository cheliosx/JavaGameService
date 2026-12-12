---
name: cocos-scene-wiring
description: "Use when adding or rewiring a UI component into an existing Cocos scene in this project: create the component script, bind @property references in Login.scene/Game.scene without breaking serialized references, save the scene, and verify with readback plus screenshots. Triggers: 新增 UI 组件、挂脚本、绑定 @property、改按钮事件、接线、加弹窗/提示/跑马灯。"
---

# 场景 UI 接线

本项目所有 UI 都是编辑器里的真实节点，`@property` 是唯一绑定方式。本技能解决“脚本写完了，怎么安全地接到场景上”。

## 适用 / 不适用

- 适用：给已有场景加组件、把新 UI 脚本挂到节点、补 `@property` 引用、加按钮回调、把弹窗/Toast 接入流程。
- 不适用：从设计图整页生成 Prefab（用 `.codebuddy/skills/funplay-cocos-ui-composition`）、纯协议层改动（见 `net-protocol.instructions.md`）。

## 前置事实

- 场景只有 `assets/scenes/Login.scene`（`LoginScene` 挂 Canvas）和 `assets/scenes/Game.scene`（`GameScene` 挂 Canvas）。
- 设计分辨率 750×1334，Canvas 位于 (375, 667)。
- `@ccclass('X')` 名 = 类名 = 文件名；每个 `.ts` 都有同名 `.meta`，uuid 由编辑器管理。
- 组件脚本放 `assets/scripts/ui/`（纯视图）或 `assets/scripts/scenes/`（场景控制器）。

## 步骤

1. **读场景与控制器**
   - 查询目标场景节点树，拿到准确的 path / uuid 和已有组件。
   - 打开对应控制器，确认它已声明（或将声明）哪个 `@property` 字段来持有新组件。
   - 若目标节点已有同类组件，复用它，不要重复添加。

2. **写脚本**
   - 按 `scene-ui.instructions.md` 的模板：`_decorator` 解构、`@property({ type, tooltip: '中文' })`、可空引用、命名导出。
   - 不写 `find` / `getChildByName`；所有依赖通过 `@property` 声明。
   - 对外只暴露必要方法（`show/hide/open/close/push`），回调用 public 字段单槽传递。

3. **挂组件与绑定**
   - 把组件加到确切节点上；一次性带上已知初始属性，减少来回。
   - 把控制器上的 `@property` 指向新组件，把组件内部的 `@property` 指向既有子节点。
   - 按钮回调用场景 `Button.clickEvents` 绑定到控制器方法，`customEventData` 用字符串（如行下标）。

4. **保护序列化引用**
   - 不改名、不删除被 `@property` 引用的节点；确需改名时，同一变更内改完所有引用方并重新绑定。
   - 不重建整棵 UI；只加/改需求涉及的节点与组件。
   - 不手写 `.scene` JSON，不复制 `.meta`。

5. **保存与验证**
   - 保存场景，然后读回：组件是否存在、`@property` 是否指向预期节点、初始 active 是否正确。
   - 截图确认视觉层级；运行脚本诊断/看日志确认无编译与运行时报错。
   - 明确区分已验证项（读回、截图）与未验证项（网络、真机、业务流程）。

## 自检清单

- [ ] 组件类名与文件名一致，`.meta` 未被手改
- [ ] `@property` 全部非空（或代码里有空值保护）
- [ ] 弹窗节点初始为关闭；Toast 根节点保持 active
- [ ] 控制器 `onLoad` 未新增业务请求；失败路径仍有中文提示
- [ ] 场景名与 `director.loadScene(...)` 一致
- [ ] 场景已保存，读回与截图均通过
- [ ] 没有残留默认测试账号/密码或调试日志

## 常见失败

| 现象 | 原因 |
| --- | --- |
| 运行时报 `Cannot read property of null` | 组件已挂但 `@property` 未绑定，或绑定节点被重建 |
| 场景打开就弹窗 | 弹窗节点初始 active 为 true |
| Toast 不消失 | 根节点被设为 inactive，`scheduleOnce` 停了 |
| 点按钮无响应 | 方法名改了但场景 `clickEvents` 未同步 |
| 下拉框错位 | 行节点未预置或 `customEventData` 不是行下标 |
| 跑马灯不滚动 | 缺 `UITransform` / `cc.Mask` / `Label.Overflow.NONE` 中的一环 |