# Pengcheng Admin Project Specification

## Purpose

`pengcheng-admin` is being advanced from a real-estate sales management system into a commercial SMB collaboration product: account and organization, OA, CRM, AI assistant, and mobile office must form complete delivery loops.

This specification is the pre-development contract for the `/goal`:

- Calibrate GitNexus before relying on code intelligence.
- Turn PRD and code evidence into executable requirements.
- Develop only after the current-state evidence, acceptance criteria, and quality gates are explicit.

## Evidence Baseline

Last calibrated on 2026-05-06.

GitNexus checkpoint index:

- Repo alias: `pengcheng-admin`
- Commit: `1ae8719`
- Files: `1080`
- Symbols: `19433`
- Edges: `40235`
- Clusters: `774`
- Processes: `300`
- Status: checkpointed on `codex/commercial-delivery-checkpoint`
- Diff impact: checkpoint release gate passed before PR integration

GitNexus PR #6 integration index:

- Repo alias: `pengcheng-admin` at `/private/tmp/pengcheng-admin-pr6-integration`
- Worktree: `/private/tmp/pengcheng-admin-pr6-integration`
- Base commit: `1ae8719`
- Files: `1210`
- Symbols: final force-analysis observations around `21.8k`
- Edges: final force-analysis observations around `44.9k`
- Clusters: final force-analysis observations around `850`
- Processes: `300`
- Status: up to date after real PR #6 merge conflict resolution; use `gitnexus status` as the authority for commit freshness because force-analysis clustering can vary slightly between runs
- GitNexus impact: `399 files changed`, `2617` changed symbols, `164` affected processes, risk `critical`

CLI code scan, excluding generated static bundle and dependency/build outputs:

- Repository files: `1063`
- Java files: `713`
- Java test files: `33`
- Vue files in Web/UniApp: `110`
- Flyway migrations: `32`
- Controller annotations: `86`
- Service/component annotations: `165`
- Mapper markers: `190`
- Data permission / tenant markers: `20`

## GitNexus Index Policy

The repository must include `.gitnexusignore` so generated output does not distort the knowledge graph.

Ignored for GitNexus:

- Maven/Node build and dependency output: `target`, `dist`, `node_modules`, `unpackage`
- Generated frontend bundle copied into Spring Boot: `pengcheng-starter/src/main/resources/static/`
- Local runtime and agent state: `.gitnexus`, `.omx/state`, `.omx/logs`, `.omx/metrics.json`, `.claude/worktrees`, `.claude/skills`, `.super-skill`

Before each development batch:

1. Run GitNexus analyze with force after changing ignore policy or branch.
2. Verify `gitnexus status` is up to date for the target branch/worktree.
3. Query the affected product loop with GitNexus MCP or CLI.
4. Run `gitnexus detect-changes` before claiming low risk.

## Existing Product State

Implemented or mostly implemented:

- RBAC, users, departments, roles, menus.
- Auth strategies: password, SMS, social, WeChat/Alipay behind feature flags.
- Realty CRM: customers, projects, alliances, visits, deals, commissions, payments, receivables, public pool.
- OA: todos, calendar/meeting, attendance, leave/compensate, notifications, chat.
- AI: chat, orchestration, memory, RAG/knowledge, MCP registry, skills, experiments.
- Mobile: UniApp pages and API mappings for workbench, customer, attendance, approval, AI, profile, chat.

Incomplete or weakly verified:

- True SaaS tenant/company model.
- Enterprise self-registration and bootstrap.
- Member invitation as a commercial onboarding flow.
- Generic CRM lead entity and custom fields.
- CRM import/export and multimedia follow-up.
- Dynamic approval engine and admin UI.
- Unified AI Copilot entry across Web, UniApp, and future native app.
- Native app packaging, push/location/OCR/scan integration.
- Production-grade observability, CI/CD release gates, and deployment hardening.

## Current Hard Blockers

No automated release-gate blocker is open on the PR #6 integration worktree.

Resolved integration blockers:

- PR #6 payment precision blockers are resolved through BigDecimal-only callback/refund paths and configurable payment tolerance.
- PR #6 public-pool claim behavior is covered by the existing mainline service tests and integration release gate.
- AI chat/MCP controller permission and audit conflicts are resolved with explicit `ai:chat:list`, `ai:mcp:list`, `ai:mcp:execute`, and `ai:mcp:manage` checks.
- Web request handling, MCP UI permissions, customer export, message notice state, scoped mappers, and generated static assets are aligned with the integrated code.

Remaining non-automatable release risks:

- Live cloud deployment, real third-party AI/payment keys, WeChat upload or experience-version checks, and customer/operator signoff still require a real environment.
- GitNexus correctly reports `critical` impact for the integration branch because PR #6 is a broad product/security/UX merge; that risk is accepted only together with the green full release gate.

## Development Rule

No commercial-delivery development batch is complete unless all of the following are true:

- GitNexus graph is fresh for the branch under development.
- OpenSpec task entry exists for the work.
- Acceptance scenarios are stated before code changes.
- `bash scripts/verify-local.sh` passes, or a narrower gate is explicitly justified and recorded.
- Any skipped gate is listed as residual risk.
