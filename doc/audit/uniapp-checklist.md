# 任务 H · 移动端 (pengcheng-uniapp) 阶段 1 诊断 Checklist

> 范围：`pengcheng-uniapp/**` · 仅诊断，不改代码  
> 基线：2026-05-04 · `npm run verify` exit 0、接口映射 31/31  
> 强约束：**不删 `utils/websocket.js`**（V3.2 已纠错，App.vue + 7 页面在用）

---

## 1. pages 当前覆盖 vs V4.0 需求

### 1.1 已落地（27 个 .vue / 13 个目录）

| 域 | 页面 | 路径 |
|---|---|---|
| 基础 | 登录 | `pages/login/index` |
| 基础 | 工作台（自定义导航） | `pages/workbench/index` |
| 基础 | 消息列表（tabBar） | `pages/index/index` |
| 基础 | 通讯录（tabBar） | `pages/contacts/index` |
| 沟通 | 私聊 | `pages/chat/index` |
| 沟通 | 群聊 | `pages/group-chat/index` |
| 沟通 | 群创建 / 群设置 | `pages/group/create`、`pages/group/detail` |
| 销售 | 客户报备 / 列表 / 详情 | `pages/customer/report`、`list`、`detail` |
| 考勤 | GPS 打卡 / 扫码 / 月报 | `pages/attendance/clock`、`sign`、`calendar` |
| 审批申请 | 请假 / 调休 / 报销 / 垫佣 / 预付佣 / 申请记录 | `pages/apply/*` |
| 审批中心 | 待审批 / 详情 | `pages/approval/list`、`detail` |
| AI | AI 对话 + 文案生成（合一） | `pages/ai/chat` |
| 个人 | 我的 / 编辑 / 改密 / 黑名单 | `pages/profile/*` |

### 1.2 V4.0 PRD §闭环⑤（移动端）缺口

| 需求来源 | 缺失页面 | 优先级 | 备注 |
|---|---|---|---|
| WP-S6-F-4 财务 | `pages/commission/list` + `detail` | **P0** | 分佣单查看 / 状态流转，对应后端 `/app/commission/*`（任务 C 区） |
| WP-S6-F-4 财务 | `pages/receivable/list` + `detail` + `overdue` | **P0** | 应收账款 / 逾期红线，金钱关键路径 |
| WP-S6-F-4 财务 | `pages/project/list` + `detail` | P1 | 移动端项目档案查看（与 PC 端 V3.2 已上） |
| PRD 闭环⑤ | 成交确认（移动端）+ 推送提醒 | P1 | 抛单成交 → 现场确认 → 客户经理推送 |
| PRD §AI 70% | `pages/ai/chat` 升级到与 PC 端 Copilot 一致 | P1 | 见 §8 |
| PRD MVP §闭环⑤ | 原生 APP 打包流水线 | P2 | 仅出方案（HBuilderX CLI / DCloud Cloud Build），不实施 |

### 1.3 抛单（spawn_task 待登记）

- 财务 API 未在 `utils/api.js` 出现 → 需后端先在 `pengcheng-admin-api` 暴露 `/app/commission/*`、`/app/receivable/*`、`/app/project/*`，由 **任务 C（财务域）** 提供契约。

---

## 2. manifest.json 多端配置

### 2.1 当前声明 vs 实际打包

| 端 | manifest 声明 | 实际跑 | 备注 |
|---|---|---|---|
| `app-plus`（5+ App） | ✅ 完整（Android 15 项权限 + iOS 空 + sdkConfigs 空） | ❌ 未验证 | 任务 H 阶段 2 P2 出方案 |
| `mp-weixin` | ✅ `appid:""` + setting + permission(userLocation) + `requiredPrivateInfos:[chooseAddress]` | ✅ **唯一在跑** | `appid` 仍空，发包前必须填 |
| `mp-alipay` | `usingComponents: true` | ❌ 未验证 | 多端兼容声明，未做条件编译验证 |
| `mp-baidu` | `usingComponents: true` | ❌ 未验证 | 同上 |
| `mp-toutiao` | `usingComponents: true` | ❌ 未验证 | 同上 |
| `quickapp` | `{}` 空 | ❌ | 可删 |

### 2.2 多端兼容差异（需逐一确认）

| 风险点 | 现象 | 影响端 |
|---|---|---|
| `pages/login/index.vue` 用 `open-type="chooseAvatar"` + `type="nickname"` 输入 | 仅微信支持 | mp-alipay / mp-baidu / mp-toutiao 全失效 |
| `pages/login/index.vue` 用 `uni.login({ provider: 'weixin' })` 拿 wxCode | 微信专用 | 其他小程序需各自 provider |
| `manifest.json` `vueVersion: "3"` + `easycom` uview-plus 3.x | OK | 所有端通用 |
| `manifest.json` 缺 H5 块（`h5: {}`）| build:h5 时走默认 | task H 阶段 3 待补 router base |
| 未使用 `// #ifdef MP-WEIXIN` 包裹的微信专属调用，在 `chat/index.vue`、`workbench/index.vue` 等需要审视 | 仅 `login/index` 加了条件编译，其余裸跑 | 跨端时崩 |

---

## 3. utils/api.js 缺口（与 V4.0 财务模块对照）

### 3.1 已覆盖

认证 ✅、私聊 ✅、群聊 ✅、文件上传 ✅、通知 ✅、工作台 ✅、客户管理 ✅、考勤 ✅、请假/调休 ✅、付款申请（报销/垫佣/预付佣）✅、审批中心 ✅、AI 对话 + 文案 ✅。

### 3.2 缺失（WP-S6-F-4）

```js
// 分佣单
getCommissionList(params)
getCommissionDetail(id)
confirmCommission(id, data)

// 应收
getReceivableList(params)
getReceivableDetail(id)
getOverdueReceivable(params)

// 项目（移动端只读）
getMobileProjectList(params)
getMobileProjectDetail(id)

// 成交确认（PRD 闭环⑤）
confirmDeal(dealId, data)
listPendingDealConfirm()
```

### 3.3 历史小问题

- `getUserInfo()` 与 `utils/auth.js` 同名导出，命名冲突（一个 API、一个本地存储读取） — 阶段 2 重命名建议为 `getCurrentUser()`。
- `wxLogin` 名字误导（既走 `loginType: 'MINIPROGRAM'`，又复用为 `loginType: 'SMS'`），建议拆为 `mpLogin` + `smsLogin`。

---

## 4. 微信小程序登录流程（auth-wechat 规范对照）

### 4.1 现状（`pages/login/index.vue`）

1. `uni.login({ provider: 'weixin' })` → 拿 `code`
2. `POST /api/app/auth/login`（`{ wxCode, loginType: 'MINIPROGRAM' }`）→ 后端拿 `openid` + 颁发 `satoken`
3. 弹窗让用户选头像（`open-type="chooseAvatar"`）+ 昵称（`type="nickname"`）
4. `setToken` → `updateAppProfile` → `wsClient.connect()` → 跳消息

### 4.2 与 auth-wechat 规范偏差

| 规范要点 | 现状 | 评级 |
|---|---|---|
| 后端在 cloud function 里拿 `wxContext.OPENID` | ❌ 走自建 SaToken 后端，**不是 CloudBase 云开发**，本项目自建 IDP | 设计差异，可接受（项目体量 + 已有 SaToken 体系） |
| 严格遵循"naturally login-free"理念 | ❌ 仍走显式登录页 | 项目业务需要（员工身份），可接受 |
| `getUserProfile` 替代废弃的 `getUserInfo` | ✅ 已用 `chooseAvatar` + `type="nickname"`（2022.10 后官方推荐） | 通过 |
| sessionKey 管理 / 登录态续期 | ❌ 仅本地 `token`，未见 `wx.checkSession` 续期 | **缺失**：长期未启动 APP，token 过期后才发现 |
| 手机号授权（`open-type="getPhoneNumber"`） | ❌ 走自有短信验证码 | 项目选型，可接受 |

### 4.3 建议（阶段 2 不动，记录）

- 启动时调用 `wx.checkSession`，失败则强制重登
- `requiredPrivateInfos` 当前只有 `chooseAddress`，若用 `chooseLocation` / `getLocation` 需补
- `appid` 在 `manifest.json` + `project.config.json` 都为空，发包硬阻塞

---

## 5. crypto-js 用法审计

### 5.1 用途定位

`utils/crypto.js` 仅做**响应解密**（AES-GCM 用 CTR 模拟，跳过 GHASH 验证），密钥来自后端 `/api/crypto/config` 下发。

### 5.2 风险评估

| 项 | 评估 |
|---|---|
| 是否在前端做敏感字段加密上传 | ❌ 没有发现"前端加密手机号 / 身份证 / 密码"的代码 |
| 密码字段 | `pages/profile/password.vue` 直发明文（依赖 HTTPS + 后端哈希），符合"前端加密只是混淆"原则 |
| AES key 来源 | 从后端拉，会话内缓存（`cryptoConfigCache`） |
| GCM 认证标签 | **被跳过**（注释明说"安全风险可控"）；意味着篡改密文不会被前端检测，**仅依赖 HTTPS** |
| 与 PC 端 (`pengcheng-ui`) 一致性 | 注释声明一致，未做对称加密验证测试 |

### 5.3 结论

- **可接受**：前端没做"假性加密敏感字段"反模式
- **建议（阶段 2 不动）**：
  - 加 `crypto-js` 单测，固化 base64.IV / ciphertext 解析行为
  - 文档化"为什么跳过 GHASH"的安全权衡（HTTPS + 后端只信任 satoken）

---

## 6. 本地存储敏感信息扫描

### 6.1 `uni.setStorageSync` 全列（7 处）

| 文件:行 | Key | 内容 | 敏感等级 |
|---|---|---|---|
| `utils/auth.js:20` | `token` | satoken 明文 | **高** |
| `utils/auth.js:42` | `userInfo` | `{userId, username, nickname, avatar}` | 中（含手机号？需查） |
| `utils/request.js:41` | `pending_submissions` | 未提交的报备/打卡/请假表单 | 中（含 phone / latitude / longitude / 金额） |
| `utils/config.js:24` | `api_base_url` | 后端 BaseURL | 低 |
| `App.vue:42` | `message_badge_count` | 未读数字 | 无 |
| `pages/profile/index.vue:196-197` | `token` / `userInfo` | 重复存储（开发遗留） | 高（重复） |

### 6.2 风险

- **小程序无 secureStorage**：`uni.setStorageSync` 在 mp-weixin 走的是 `wx.setStorageSync`，**已自动加密+绑定用户**（微信白皮书声明），但**仍可被同小程序内的恶意第三方代码读取**。
- 项目实际未启用第三方 SDK，可接受。
- **`pending_submissions` 含 GPS 经纬度 + 客户手机号**：当用户换设备 / 卸载小程序时残留风险存在。建议加 24h TTL（阶段 2 修）。
- **App 端（5+）打包后**：iOS Keychain / Android EncryptedSharedPreferences 才算 secureStorage；`uni.setStorageSync` 在 App 是普通 plist / SQLite。**如未来上 V4.0 闭环⑤原生 APP，必须迁移 token 到 plus.storage 或自定义 Keychain 模块。**

### 6.3 建议（阶段 2）

- `utils/auth.js` 增加 `tokenExpireAt` 字段，进入 App 时检查
- `pending_submissions` 加 `expireAt`（创建时间 + 24h）
- `pages/profile/index.vue:196-197` 重复 `setStorageSync('token')` 是开发期遗留，删除（属于 P2 简化）

---

## 7. 性能（长列表 / 分包 / 图片懒加载）

### 7.1 长列表

| 页面 | 列表实现 | 虚拟滚动 | 风险 |
|---|---|---|---|
| `pages/customer/list` | `scroll-view` + `@scrolltolower` 分页（pageSize=20） | ❌ 无 | 大于 500 条可能卡 |
| `pages/chat/index` | `scroll-view` + `@scrolltoupper` 分页 | ❌ 无 | 历史消息无上限累积，长聊天卡 |
| `pages/group-chat/index` | 同上 | ❌ 无 | 同上 |
| `pages/index/index` | 联系人列表（数据量小） | 不需要 | OK |
| `pages/approval/list` | 待查 | ❌ 无 | 待审批量大时卡 |
| `pages/contacts/index` | 待查 | ❌ 无 | 通讯录全量拉，未分页 |

→ 阶段 2 P1：客户列表、聊天列表接 `<recycle-view>`（uni-app）或 `uni-list-item` 复用。

### 7.2 分包

- `pages.json` **未声明 `subPackages` / `preloadRule`**
- 主包目前 27 页，`uview-plus` 全量引（easycom autoscan = true）
- 微信小程序主包 ≤ 2MB 限制：**当前 vendor 估计已逼近**（uview-plus 3.3.36 全量约 1.3MB）
- 建议（阶段 2 P1）：
  - `pages/apply/*`、`pages/profile/*`、`pages/group/*` 拆分包
  - 财务 P0 新增页直接进 `pages-finance/` 分包
  - `easycom` 改为按需 import（`uview-plus` 支持 `unplugin-auto-import`）

### 7.3 图片懒加载

- 全量页面**未发现 `lazy-load`** 属性（grep 0 命中）
- 客户头像 / 群头像 / 聊天图片均裸 `<image>`，进入页面瞬间全部请求
- 阶段 2 P1：`<image lazy-load>` 全局加上（mp-weixin / 百度系小程序均支持）

---

## 8. pages/ai 完成度（V4.0 PRD 标 70%）

### 8.1 现状（`pages/ai/chat.vue`）

- ✅ 单轮对话（`POST /app/ai/chat`）
- ✅ conversationId 维护多轮上下文
- ✅ 营销文案生成（`POST /app/ai/copywriting`）
- ✅ 错误重试 / loading 三点动画 / 复制 / 选项芯片
- ❌ **流式响应**（PC Copilot 已用 SSE，移动端是阻塞 POST）
- ❌ 历史会话列表（PC 有侧边栏切换会话，移动端没有）
- ❌ 上下文持久化（杀进程后丢失）
- ❌ 工具调用 / Function Calling（PC Copilot V4.0 PRD 已规划：客户分析、销售数据查询）
- ❌ MCP Server 接入（与任务 E 联动）
- ❌ 客户分析（API `aiCustomer/analyze` 在 mapping 里有，但 `utils/api.js` 没暴露 + 没页面入口）

### 8.2 完成度评估

| 维度 | PC Copilot | 移动端 chat.vue | 估算 |
|---|---|---|---|
| 单轮 + 多轮 | ✅ | ✅ | 100% |
| 流式 | ✅（SSE） | ❌ | 0% |
| 工具调用 | ✅（部分） | ❌ | 0% |
| 历史会话 | ✅ | ❌ | 0% |
| 客户分析联动 | ✅ | ❌（API 缺暴露） | 0% |
| 文案生成 | ✅ | ✅ | 100% |
| **加权（流式 30% + 工具 20% + 历史 15% + 客户 15% + 基础 20%）** |  |  | **约 35%** |

→ PRD 标 70% 的依据应是"基础对话 + 文案 + 错误处理已完整"（结构性 70%）。功能性差距明显。**阶段 2 P1 需要补流式 + 历史会话**。

---

## 9. 跨模块抛单（spawn_task 用）

| 发现于 | 归属 | 描述 |
|---|---|---|
| `utils/api.js` 缺财务 API | **任务 C 财务域** | 后端先在 `pengcheng-admin-api` 暴露 `/app/commission/*`、`/app/receivable/*`、`/app/project/*` |
| AI 流式 / 工具调用差距 | **任务 E AI** | PC Copilot 与 mp 端 AI 对话能力对齐 |
| 微信小程序登录 sessionKey 续期 | **任务 A 系统底座** | `wx.checkSession` 需要后端配合 sessionKey 缓存 |
| `pages/customer/duplicate-check`、`addCustomerVisit` 在 mapping 文档但前端没有 | **任务 B 销售** | 接口契约对齐 |
| `mp-alipay` / `mp-baidu` / `mp-toutiao` 兼容验证 | 任务 H 自身 P2 | 仅出方案 |

---

## 10. 优先级汇总

### P0（阶段 2 必做）

1. **`pages/commission/list` + `detail`**（依赖任务 C 后端）
2. **`pages/receivable/list` + `detail` + `overdue`**（依赖任务 C 后端）
3. **`utils/api.js`** 补齐 commission / receivable / project / dealConfirm
4. **manifest.json `appid`** 占位提示（发包硬阻塞，文档级别）

### P1（阶段 2 优先做）

1. `pages/project/list` + `detail`（移动端只读）
2. 成交确认移动端页面 + dataChange 推送提醒
3. `pages/ai/chat` 升级流式 + 历史会话
4. `<image lazy-load>` 全量补全
5. 主包瘦身（分包：apply、profile、group、finance）
6. `customer/list`、`chat/index` 长列表虚拟滚动
7. token 过期检查（`tokenExpireAt`） + `pending_submissions` 24h TTL

### P2（阶段 2 仅出方案）

1. **原生 APP 打包流水线**：HBuilderX CLI 本地 + DCloud Cloud Build 云打包 + Fastlane 上架方案，写到收尾报告
2. 跨小程序兼容（mp-alipay / mp-baidu / mp-toutiao）适配方案
3. `crypto.js` 单测 + GHASH 安全权衡文档

---

## 11. 验证基线

```
npm run verify          → exit 0（接口映射 31/31）
npm run build:h5        → 阶段 1 未跑，阶段 3 验证
mp-weixin build         → 微信开发者工具 CLI（appid 待填）
```

---

**阶段 1 诊断完毕，等待用户确认后进入阶段 2。**
