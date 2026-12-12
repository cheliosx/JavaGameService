---
description: "extensions/funplay-cocos-mcp 扩展开发规则：CommonJS 与 2 空格风格、工具注册与 i18n/文档同步、语法与测试命令、安全校验与本地配置边界。"
applyTo: "extensions/funplay-cocos-mcp/**"
---

# MCP 扩展开发规则

## 运行时与风格

- Node >= 18，编辑器扩展入口 `browser.js` / `scene.js`，面板入口 `panel/index.js`。
- **CommonJS**：`'use strict'` + `require` / `module.exports`；不要引入 ESM 语法。
- **2 空格缩进**（与游戏 TS 的 4 空格不同），单引号，分号。
- 工具注册集中在 `lib/tool-registry.js`，能力实现在 `lib/tools/*.js`，工具暴露由 `lib/tool-profiles.js` 控制。

## 修改后的必做同步

1. 新增/修改工具或参数：同步 `lib/tool-registry.js` 与 `docs/TOOLS.md`。
2. 面板/工具描述文案：同时更新 `i18n/en.js` 与 `i18n/zh.js`，面板里使用 `i18n:` 前缀键。
3. 版本与变更记录：功能变更写入 `CHANGELOG.md`，发布流程见 `RELEASE_WORKFLOW.md`、`RELEASE_CHECKLIST.md`。
4. 多语文档：`README.md`、`readme.zh.md`、`readme.en.md`、`README_CN.md` 并存，改功能要同步对应描述。

## 校验命令（在扩展目录执行）

```bash
npm run check        # node --check 全量语法检查
npm test             # node --test（仓库当前没有测试文件）
npm run docs:check   # 工具文档与注册表一致性
npm run pack:dry-run # 发布包内容核对
```

只有在准备发布时才跑 `npm run release:verify`（全量校验 + 打包）。

## 安全边界

- `execute_javascript` 的安全检查在 `lib/javascript-safety.js`；除非明确评审过代码与路径，不要关闭。
- 文件路径必须经 `lib/path-safety.js` 校验，禁止把外部输入直接拼进 `fs` / `require` 路径。
- 写入使用 `lib/atomic-file.js` 的原子写，不要直接 `fs.writeFileSync` 覆盖。
- 不记录密钥、令牌、用户明文凭据到日志或交互记录。

## 本地配置不要当源码改

- `funplay-cocos-mcp.config.json`（端口 `27609`、`portMode`、工具暴露、自动启动）与 `.mcp.json` 是本机运行状态，含本机绝对路径；不要把它们当作扩展源码提交或改写。
- 该文件中的 `clientConfigEntries` 存在历史拼写错误（`clinet`），实际目录为 `client`；如要修正需确认影响范围，不要顺手批量替换。