# 商业交付验收说明

本文档是 `pengcheng-admin` 从当前代码状态进入客户试运行前的验收基线。结论必须以源码、OpenSpec、GitNexus 知识图和本地/发布门禁为准，PRD 只能作为需求背景。

## 1. 发布结论

当前状态：具备商业试运行候选条件，PR #6 已在商业交付集成分支真实合入并通过自动化发布门禁。

- 已闭环：账号/组织、OA、CRM 首发范围、AI Copilot/MCP、UniApp 移动办公、CI/CD 本地门禁。
- 已自动化：后端测试、Web typecheck/build、UniApp API/原生能力核验、OpenSpec 严格校验、Docker Compose 静态配置冒烟、GitNexus 重新索引和变更影响分析。
- 需人工确认：集成分支推送/PR 处理、真实云环境部署、微信开发者工具上传/体验版、第三方 AI/支付密钥、客户现场账号和角色数据。

## 2. 交付门禁

交付候选必须通过以下命令：

```bash
bash scripts/verify-local.sh --full
bash scripts/release-check.sh
openspec validate --all --strict --json
node /Users/pengchengkeji/GitNexus/gitnexus/dist/cli/index.js analyze --force --skip-agents-md /Users/pengchengkeji/Documents/GitHub/pengcheng-admin
```

GitNexus 重新索引后，还要通过 MCP 或 CLI 执行 `detect_changes(repo="pengcheng-admin", scope="all")` / `detect-changes --scope all` 并阅读影响面。PR #6 集成分支当前风险等级为 `critical`，这是跨域大合并的正确结果；结论以受影响文件、流程和已运行门禁共同判断，不把风险标签当成唯一结论。

## 3. 运维验收

发布前由运维或交付负责人逐项确认：

- `.env` 已替换默认数据库、Redis、PostgreSQL、MinIO、AI、微信、支付密钥。
- `docker compose --env-file <env> -f docker-compose.yml config -q` 通过。
- MySQL、Redis、PostgreSQL/PGVector、MinIO、应用、Nginx 健康检查通过。
- Flyway 迁移已执行，组织邀请和 MCP 工具权限迁移存在。
- 后台 `admin` 默认密码已修改，角色、菜单、数据权限按客户组织初始化。
- Web 管理后台 `/api` 反向代理指向生产 API。
- UniApp `manifest.json` 的微信 `appid`、`getLocation` 私有信息声明、位置权限说明与客户小程序一致。
- AI 供应商 Key 可用；无 Key 时 AI 功能以受控失败方式提示，不阻断 OA/CRM 主流程。
- 支付回调密钥、证书序列号、商户号已经在真实环境核对；回调幂等测试通过。
- 日志、上传目录、数据库备份、对象存储备份和回滚窗口已配置。

## 4. 客户验收旅程

客户验收按以下旅程执行：

- 登录与组织：创建创始账号并填写公司名；确认公司根部门创建；管理员发出成员邀请；被邀请用户登录后接受邀请；错误用户无法接受同一邀请码。
- OA：移动端 GPS 打卡；请假和调休申请；待办创建、更新、完成、取消；会议日程创建和查看；公告未读/已读；审批详情和同意/拒绝。
- CRM：客户报备、到访、成交、项目/联盟/佣金/付款关联；公海池列表、配置、回收、领取；客户 CSV 导出字段正确且手机号脱敏。
- AI：Web 和移动端 Copilot 返回同一响应字段；MCP 工具列表受权限控制；工具执行有审计记录；无权限用户无法执行。
- 移动：工作台快捷入口、考勤、审批、客户详情、AI 聊天页面均能打开；本地导航目标存在；App API 均走 `/api/app/*`。
- 管理后台：角色数据权限可见可改；自定义数据权限必须选择部门；系统公告、文件、用户、菜单、部门管理可用。

## 5. 首发延期项

以下能力不属于首个商业交付范围，不能在验收中当作缺陷：

- 独立 CRM 线索实体。
- 动态 CRM 自定义字段。
- 客户写侧批量导入。
- 全量物理 `tenant_id` SaaS 隔离。
- 移动 App 商店发布与真机全机型兼容认证。

启用上述能力前，必须先更新 OpenSpec、实现测试和 GitNexus 影响评估。
