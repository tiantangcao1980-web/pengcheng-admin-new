# Commercial Delivery Design

## Source Of Truth

Use this order of authority for delivery decisions:

1. OpenSpec requirements under `openspec/`.
2. Current code evidence from GitNexus and CLI scan.
3. `doc/PRD-V4.0-新产品需求文档.md`.
4. Existing delivery docs: `doc/DELIVERY-CHECKLIST.md`, `doc/TRIAL-RUN-CHECKLIST.md`, `doc/DEV-PLAN-V3.2.md`.
5. Archived V3 material for historical reference only.

## Knowledge Graph Verification

GitNexus is considered trustworthy only when all checks pass:

- `.gitnexusignore` exists and excludes generated frontend static output.
- `gitnexus status` reports the branch commit as current.
- `gitnexus list` stats roughly match a CLI scan after exclusions.
- A query for static bundle concepts no longer returns generated asset route maps as primary results.
- Domain queries return source files, tests, controllers, services, or mappers rather than generated JS assets.

## Current Architecture Shape

Backend:

- Multi-module Maven Spring Boot 3 application.
- Modules are layered across `pengcheng-common`, `pengcheng-infra`, `pengcheng-core`, `pengcheng-api`, `pengcheng-job`, and `pengcheng-starter`.
- API modules expose admin, app, and web controllers.
- Core modules hold realty, system, AI, HR, message, auth, file, and gen capabilities.
- Infra modules hold DB, Redis, pay, OSS, SMS, social, websocket, push, mail, crypto, and WeChat support.

Frontend:

- `pengcheng-ui` is Vue 3 + Naive UI Web admin.
- `pengcheng-uniapp` is the current mobile client.
- `pengcheng-starter/src/main/resources/static` is generated output and must not be used for architecture analysis.
- Web and UniApp request wrappers consume backend `{ code, message, data }` responses; UniApp still accepts legacy `msg` only as a compatibility alias.

Data:

- Flyway migrations live under `pengcheng-starter/src/main/resources/db/migration`.
- Current code scan found `32` migration files.

## Delivery Risk Model

P0 risks block commercial delivery:

- Local verification script fails.
- Money amounts use floating-point types in payment or finance logic.
- Payment tolerance is hard-coded instead of configuration-driven.
- Public-pool claim behavior violates tests or data isolation expectations.
- GitNexus index is stale or polluted by generated assets.

P1 risks block customer pilot:

- Tenant/company onboarding is not a first-class loop.
- App/mobile core journeys are not verified on real devices.
- AI tool execution lacks permission/whitelist/audit coverage.
- Data permission coverage is partial.
- CI/CD and release packaging are missing or unverifiable.

P2 risks block scale:

- Observability, SLOs, rate limits, dashboards, and audit reporting are incomplete.
- CRM custom fields and generic lead model are absent.
- Approval workflow is not configurable by administrators.

## Delivery Lanes

Lane 0: Trust and unblock.

- Commit/keep GitNexus ignore policy.
- Fix PR #6 test failures.
- Re-run GitNexus and `scripts/verify-local.sh`.
- Resolve conflicts and stabilize the delivery branch.

Lane 1: Commercial MVP foundation.

- Account/company bootstrap and invitations.
- Permission/data-scope coverage and admin configuration.
- Error code, validation, frontend request consistency.
- Deployment and CI/CD minimum gate.

Error code contract:

- `200` success.
- `400` validation or bad request.
- `401` unauthenticated; clients clear local session and route to login.
- `403` authenticated but forbidden.
- `409` business conflict such as duplicate protected customer report.
- `500` business or internal fallback error; backend should provide a safe non-empty message.

Lane 2: Core business loops.

- OA acceptance journeys.
- CRM generic lead/customer/custom-field/import-export journey.
- AI assistant unified Copilot journey.
- Mobile office journey.

Lane 3: Release hardening.

- Observability.
- E2E journeys.
- Performance and security checks.
- Release checklist and operator documentation.
