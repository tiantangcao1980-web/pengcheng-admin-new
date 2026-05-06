# Pengcheng Admin Project Specification

## Purpose

`pengcheng-admin` is being advanced from a real-estate sales management system into a commercial SMB collaboration product: account and organization, OA, CRM, AI assistant, and mobile office must form complete delivery loops.

This specification is the pre-development contract for the `/goal`:

- Calibrate GitNexus before relying on code intelligence.
- Turn PRD and code evidence into executable requirements.
- Develop only after the current-state evidence, acceptance criteria, and quality gates are explicit.

## Evidence Baseline

Last calibrated on 2026-05-06.

GitNexus main index:

- Repo alias: `pengcheng-admin`
- Commit: `60542ae`
- Files: `1043`
- Symbols: `18629`
- Edges: `38815`
- Clusters: `721`
- Processes: `300`
- Status: up to date
- Diff impact: no indexed code changes detected

GitNexus PR #6 index:

- Repo alias: `pengcheng-admin-pr6`
- Worktree: `/tmp/pengcheng-admin-gitnexus-pr6`
- Commit: `46ed0fa`
- Files: `1169`
- Symbols: `21037`
- Edges: `43463`
- Clusters: `813`
- Processes: `300`
- Compare against main: `284 files changed`, `20839 insertions`, `1537 deletions`
- GitNexus impact: `2590` changed symbols, `163` affected processes, risk `critical`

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

PR #6 cannot be treated as releasable until `scripts/verify-local.sh` passes.

Observed failures:

- `BigDecimalAuditTest.noDoubleAmountFields`
  - `PaymentService.java` still uses `Double amount`.
  - `AlipayService.java` still uses `Double amount`.
  - `AlipayNotifyController` also exposes an amount `Double` in code scan and should be reviewed.
- `BigDecimalAuditTest.noHardcodedToleranceInPaymentService`
  - `PaymentService` still has hard-coded `new BigDecimal("0.01")`.
- `CustomerPoolServiceTest.claimFromPublicPoolClaimsCustomer`
  - Expected public-pool claim side effect count differs from actual.
- `CustomerPoolServiceTest.claimFromPublicPoolRejectsNonPublicCustomer`
  - Non-public customer claim is not rejected as expected.

## Development Rule

No commercial-delivery development batch is complete unless all of the following are true:

- GitNexus graph is fresh for the branch under development.
- OpenSpec task entry exists for the work.
- Acceptance scenarios are stated before code changes.
- `bash scripts/verify-local.sh` passes, or a narrower gate is explicitly justified and recorded.
- Any skipped gate is listed as residual risk.
