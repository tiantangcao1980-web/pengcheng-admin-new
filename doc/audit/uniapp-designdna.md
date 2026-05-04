# 任务 H · 移动端 (pengcheng-uniapp) Design DNA 审计

> 范围：`pengcheng-uniapp/uni.scss` + `App.vue` 全局 + 27 个 `.vue` 页面  
> 方法：DESIGN.md 风格审计 + 与 PC 端 (`pengcheng-ui`) 对照 + 移动端友好度  
> 阶段 1 仅诊断 · 不动业务代码

---

## 1. Purpose Statement（设计意图）

为房产销售一线员工提供「微信原生级一致感」的轻办公小程序：报备 / 打卡 / 审批 / IM / AI 助手都在一个微信小程序里 30 秒可达；视觉与微信生态保持完全无割裂感（绿色 + 圆角 + iOS HIG 字体），降低培训成本。

---

## 2. Aesthetic Direction（美学方向）

**Wechat-native flat utilitarian** — 不走品牌差异化，不做高对比当代主义；克制、可读、单手可操作。

| 维度 | 取向 |
|---|---|
| 风格 | 微信原生 flat（非 Neumorphism / 非 Glassmorphism / 非 Material 3） |
| 反差 | 低中等（白底 + 微信绿强调色 + 灰阶层级） |
| 圆角 | 大圆角时代（卡片 16rpx / FAB & 按钮全圆 88rpx → 44rpx 半径） |
| 阴影 | 极轻（`0 4rpx 16rpx rgba(0,0,0,0.08)`），无强投影 |
| 渐变 | 仅头部 / 主按钮 / 统计卡使用线性渐变（深绿 → 微信绿 → 浅绿三段） |
| 装饰 | 几乎无（无 illustration、无 gradient mesh） |
| 字体 | 系统栈（PingFang SC / 微软雅黑），不引入 web font |

---

## 3. Color Palette（色板）

### 3.1 品牌主色（来自 `uni.scss`）

| Token | 值 | 用途 |
|---|---|---|
| `$brand-primary` | **#07C160** | 微信绿 · 主按钮 / 链接 / 选中态 |
| `$brand-primary-light` | #38D677 | 渐变中段 |
| `$brand-primary-lighter` | #69E599 | 浅色填充 |
| `$brand-primary-dark` | **#059B4B** / #06AD56 | 渐变深端 / 头部 |
| `$brand-primary-bg` | #E8F8EE | 选中行 / 提示框背景 |
| `$brand-success` | #07C160 | 与主色复用 |
| `$brand-warning` | **#FAAD14** | 警告（部分页用 `#FA8C16` / `#D46B08`，未统一） |
| `$brand-error` | **#E53E3E** | 错误（部分页用 `#F5222D` / `#FA5151`，未统一） |

### 3.2 中性色

| Token | 值 | 用途 |
|---|---|---|
| `$text-primary` | #1A1A1A | 一级文字 |
| `$text-secondary` | #4A4A4A | 二级 |
| `$text-muted` | #999999 | 辅助 / 时间戳 |
| `$bg-page` | #EDEDED | 全局页面底（微信原生灰） |
| `$bg-white` | #FFFFFF | 卡片底 |
| `$bg-grey` | #F5F5F5 | 输入框 / hover |
| `$border-color` | #E5E5E5 | 分隔线 |
| `$chat-bubble-self` | **#95EC69** | 自己气泡（微信原生绿） |
| `$chat-bubble-other` | #FFFFFF | 对方气泡 |

### 3.3 拓展色（页面内硬编码，**未进 uni.scss**）

| 色值 | 出现处 | 类型 |
|---|---|---|
| `#1890FF` | 工作台九宫格 / 自己头像（chat） | 蓝（信息） |
| `#722ED1` | 工作台到访录入 | 紫 |
| `#FA8C16` | 工作台考勤 | 橙 |
| `#13C2C2` | 工作台扫码 | 青 |
| `#F5222D` | 错误 / FAB 警示 | 红 |
| `#EB2F96` | 工作台审批 | 玫红 |
| `#2F54EB` | 工作台 AI | 深蓝 |

→ **诊断**：warning / error 同概念三种值并存（`FAAD14/FA8C16/D46B08`、`E53E3E/F5222D/FA5151`）。Ant Design 调色板抽样痕迹明显，未做项目级统一。

---

## 4. Typography（字体）

### 4.1 字体栈（`App.vue`）

```
-apple-system, BlinkMacSystemFont, 'Helvetica Neue', Helvetica,
'PingFang SC', 'Microsoft YaHei', Arial, sans-serif
```

→ 完全系统栈，符合 Apple HIG / 微信小程序 默认。**无衬线、无可变字重、无 web font**。

### 4.2 字阶（`uni.scss`）

| Token | 值 | 用途 |
|---|---|---|
| `$font-xs` | 22rpx (≈11pt) | 极小辅助（建议下限） |
| `$font-sm` | 24rpx (≈12pt) | 二级文字 / 标签 |
| `$font-base` | **28rpx (≈14pt)** | 正文 |
| `$font-md` | 30rpx | 按钮 |
| `$font-lg` | 32rpx | 小标题 |
| `$font-xl` | 36rpx | 卡片标题 |
| `$font-xxl` | **44rpx** | 统计大数 / 应用名 |

### 4.3 字重

- 主要使用 `400 / 500 / 600 / 700` 四档；`font-weight: 600` 用于 section title 和卡片标题，符合移动端可读性。
- 未使用 letter-spacing（除 `app-name`、`nav-title` 加 2-4rpx 用于品牌氛围）。

---

## 5. Layout Strategy（布局策略）

### 5.1 模式

- **栈式页面 + 固定底栏 / 固定 FAB**（典型 iOS / 微信形态）
- 工作台：自定义 header（绿色渐变） + 九宫格（4 列）+ 通知列表
- 列表页：固定筛选栏 + scroll-view + FAB
- 聊天页：scroll-view 占满 + 底部输入栏（含安全区）
- 间距体系：8rpx 步进（16/20/24/32/40/48）

### 5.2 关键布局风险

| 项 | 评估 |
|---|---|
| 安全区 (`env(safe-area-inset-bottom)`) | ✅ App.vue 全局类 + chat 输入栏使用 |
| 自定义 navigationBar（workbench、login、attendance/clock、profile） | ✅ 取 `statusBarHeight` 适配刘海 |
| 横屏 / 折叠屏 | ❌ 未声明 / 未做适配 |
| 暗黑模式 | ❌ 仅 PC 端 `pengcheng-ui` 有 dark-theme，uniapp 无 |

---

## 6. 图标 / 插画

- 全量 `uview-plus`（u-icon），易混的图标如 "edit-pen"、"integral"、"order"、"checkbox-mark" 在 PC 端 (Naive UI / lucide) 无对应，跨端图标不可复用。
- 无插画 / Lottie / SVG 自绘。
- TabBar 用 PNG（按 CLAUDE.md 规范）：`static/tabbar/{workbench,chat,contacts,profile}{,-active}.png`。

---

## 7. 与 PC 端 (`pengcheng-ui`) 对照

### 7.1 一致项

| 维度 | uniapp | pengcheng-ui | 一致 |
|---|---|---|---|
| 系统字体栈优先 | ✅（PingFang SC） | ✅（Inter + PingFang SC fallback） | 接近 |
| 圆角语言 | 卡片 16rpx ≈ 8px | 卡片 8-12px | 一致 |
| 中性色层级 | #1A1A1A / #999 / #E5E5E5 | #1F2937 / #6B7280 / #E5E7EB | 风格接近 |
| 错误 / 成功语义 | 红 / 绿 | 红 / 绿 | 一致 |
| 列表分隔 | 1rpx 浅灰 | 1px 浅灰 | 一致 |

### 7.2 不一致项

| 维度 | uniapp | pengcheng-ui | 差异等级 |
|---|---|---|---|
| **主色** | **#07C160 微信绿** | **Naive UI 默认蓝**（`#18A058` 绿系？需复测，至少不是微信绿） | **高** |
| 字体首选 | PingFang SC（系统） | **Inter**（web font） | 中 |
| 页面底色 | **#EDEDED** 微信原生灰 | **#F3F4F6** Tailwind gray-100 | 中 |
| 暗黑模式 | ❌ 无 | ✅ 有（`body.dark-theme`） | 高 |
| 组件库 | uview-plus 3.3.36 | Naive UI 2.x | 高（图标语义对不齐） |
| 渐变使用 | 头部 / 按钮 / 统计卡均渐变 | 极克制 | 中 |
| 聊天气泡色 | `#95EC69` 微信绿 | （无 IM） | — |
| Warning / Error 实际值 | `FAAD14/FA8C16/D46B08`、`E53E3E/F5222D/FA5151` 三套并存 | 走 Naive UI 主题 token | 中（uniapp 内部不统一更严重） |

### 7.3 影响

- **品牌不一致**：员工在 PC 端是企业蓝/绿，切到小程序变微信绿，认知割裂
- **暗黑模式**：PC 已有 → 移动端需求会陆续提（V4.0 PRD 未列，但已是基线）
- **建议（阶段 2 不动）**：
  - 立项时决定"是否拥抱微信绿"，统一文档
  - uniapp 端把分散的 warning/error 收敛到 `uni.scss` 三档

---

## 8. 移动端友好度

### 8.1 手指点击区（≥ 44pt = 88rpx ≈ 44px @1x）

| 元素 | 当前尺寸 | 评估 |
|---|---|---|
| 主按钮（登录、确认、生成文案） | **88rpx 高** | ✅ 达标 |
| TabBar | 系统组件 | ✅ 达标 |
| FAB（客户列表）| 取自 `pages/customer/list`（class="fab-btn"，未读源码） | 待复核 |
| 工作台九宫格 icon | **88rpx × 88rpx** | ✅ 达标（item 容器更大） |
| 输入栏关闭按钮（login popup） | 56rpx | ⚠️ 略小（建议 ≥ 80rpx 可点区，icon 视觉 28rpx） |
| AI chat send 按钮 | **72rpx 圆形** | ⚠️ 临界（建议 ≥ 80rpx） |
| 申请记录 / 通知项 | 整行可点（高度 ≥ 88rpx） | ✅ 达标 |
| 聊天历史"查看更多消息" | 文字按钮，padding 待复核 | 待复核 |
| 时间戳点击 / 头像点击 | 头像 56rpx | ⚠️ 略小 |

### 8.2 滑动反馈

| 项 | 评估 |
|---|---|
| `scroll-view` 下拉刷新 | ✅ 工作台、客户列表、聊天均 `refresher-enabled` |
| `:active` 态按钮反馈 | ✅ 主按钮 `:active { opacity: 0.85 }` |
| 长按消息 | ✅ chat 用 `@longpress="handleMsgLongPress"` |
| 滑动删除（联系人 / 黑名单） | ❌ 未发现 swipe-action（uview-plus `u-swipe-action`） |
| 触觉反馈 (`uni.vibrateShort`) | ❌ 全项目零调用 |

### 8.3 空状态

| 页面 | 空状态 | 评估 |
|---|---|---|
| 客户列表 | ✅ `u-icon order` + "暂无客户" | OK |
| AI chat | ✅ 欢迎页 + 4 个建议词 chip | 优秀 |
| 工作台通知 | ✅ "暂无通知" | OK |
| 通讯录 / 黑名单 / 申请记录 | 待复核 | 待补 |

→ 空态图标偏单一（u-icon 简笔），无插画级别（PRD 闭环⑤未要求，可接受）。

### 8.4 错误态

| 项 | 评估 |
|---|---|
| 网络异常 | ✅ `request.js` 统一 `uni.showToast({ title: '网络异常...' })` |
| 401 自动跳登录 | ✅ |
| AI chat 错误 + 重试 | ✅ 红色文字 + retry button |
| 离线缓存（`pending_submissions`） | ✅ POST 失败时自动缓存 + 网络恢复提醒 |
| 分页加载失败 | 待复核（`load-tip` 仅显示 loading / no-more） |
| 表单字段级错误 | ❌ 全部走 toast，无 inline error（移动端可接受） |

### 8.5 总评

| 维度 | 评分 |
|---|---|
| 触达性（手指点击区） | 7/10（主按钮达标，部分图标按钮临界） |
| 滑动反馈 | 6/10（缺触觉反馈 + 缺 swipe-action） |
| 空状态 | 7/10（基础齐全，缺插画感） |
| 错误态 | 8/10（离线缓存优秀，缺 inline error） |
| 安全区 / 状态栏 | 9/10（自定义 nav 都做了） |
| 暗色 | 0/10（无） |
| **加权** | **6.5/10** |

---

## 9. 阶段 2 改进建议（不在本阶段执行）

### 视觉

1. 统一 warning/error 到 `uni.scss` 单一 token
2. 三套小程序主题（mp-weixin / mp-alipay / mp-baidu / mp-toutiao）的 native UI 差异收敛
3. 评估"是否引入 dark-theme"（PC 端已有）

### 触觉

1. 关键操作（打卡成功、报备成功、审批通过）补 `uni.vibrateShort`
2. `pages/contacts/index`、`pages/profile/blacklist` 加 `u-swipe-action`

### 触达

1. 所有图标按钮的 hit area ≥ 88rpx（视觉可保留 56rpx，但 padding 撑到 88rpx）
2. 头像点击区扩大到 80rpx

### 一致性

1. PC ↔ 移动端 brand color 决策落到 `doc/DESIGN-SYSTEM.md`
2. AI 对话视觉与 PC Copilot 对齐（流式光标、消息卡片样式）

---

**Design DNA 审计完毕，等待用户确认后进入阶段 2。**
