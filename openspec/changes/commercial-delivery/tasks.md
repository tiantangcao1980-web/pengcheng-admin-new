# Commercial Delivery Tasks

## Prompt-To-Artifact Checklist

| User requirement | Artifact / evidence | Status |
|---|---|---|
| Use CLI or MCP for code-level scan | GitNexus MCP queries, GitNexus CLI status/list/detect-changes, `rg` CLI scan counts | Done |
| Verify and optimize GitNexus knowledge graph | `.gitnexusignore`, refreshed GitNexus indexes, generated static assets removed from route noise | Done |
| Ensure information accuracy before development | `openspec/project.md` evidence baseline and GitNexus policy | Done |
| Use goal-prompt-builder or OpenSpec for project specification | OpenSpec-style files under `openspec/` | Done |
| Use `/goal` for full development and testing toward commercial delivery | Active thread goal plus this task plan | In progress |

## Lane 0: Trust And Unblock

- [x] Add `.gitnexusignore` to exclude generated static bundle and local runtime state.
- [x] Rebuild main GitNexus index.
- [x] Build PR #6 GitNexus index in an isolated worktree.
- [x] Run code-level CLI scan and record counts.
- [x] Run GitNexus MCP queries for account/org, CRM, OA/mobile, AI/MCP, and known blockers.
- [x] Create OpenSpec project and commercial-delivery change files.
- [x] Keep `.gitnexusignore` in the active delivery branch so GitNexus excludes generated static bundles and local runtime state.
- [x] Fix payment money precision blockers on the active main worktree.
- [x] Replace hard-coded payment tolerance with configuration on the active main worktree.
- [x] Verify current main public-pool claim behavior stays green.
- [x] Re-run `bash scripts/verify-local.sh` until green on the active main worktree.
- [x] Port/recheck equivalent payment and public-pool fixes before merging PR #6 or a successor branch.
- [x] Resolve PR #6 merge conflicts.
- [x] Re-run GitNexus `detect-changes` after conflict resolution.

## Lane 1: Commercial MVP Foundation

- [x] Add web registration company-name field and backend company-root department bootstrap.
- [x] Add/verify member invitation commercial onboarding flow.
- [x] Harden organization invite acceptance with recipient binding, blank-code guard, and future-expiry validation.
- [x] Establish initial tenant/company data model decision: tenant-ready via company root departments; full SaaS `tenant_id` remains deferred.
- [x] Expand `@DataScope`/data permission coverage to high-frequency business mappers. Payment request, commission, project, and receivable plan paging now use scoped mappers.
- [x] Add administrator-facing data permission configuration UI or document why it is deferred. Existing role management data-scope editor is now visible in the role table and guards custom scopes without department selection.
- [x] Complete validation and error-code dictionary. Backend dictionary now registers 400/401/403/409/500 and global fallback exceptions return non-empty messages.
- [x] Make frontend request/error handling align with backend error codes. Web and UniApp request wrappers now share local error-code dictionaries and prefer backend `message` with legacy `msg` compatibility.
- [x] Establish CI/CD gates for backend, frontend, and UniApp verification. GitHub Actions CI now runs backend Maven verify, Web typecheck/build, and UniApp verify from correct repository-root paths; CD now runs the same release gates before Docker push.

## Lane 2: Business Closed Loops

- [x] OA: verify attendance, leave/compensate, todo, meeting, notification, and approval journeys.
- [x] OA/App approval detail: normalize simple approval statuses for mobile and reject missing approval decisions before mutation.
- [x] OA/Mobile attendance: remove unsupported photo upload path, keep GPS clock on `/api/app/attendance/clock`, and reject malformed clock/sign parameters with `400`.
- [x] OA/User notices: return and filter per-user read state for `/api/sys/notice/my`, and mark missing notice relations as read when opened.
- [x] OA/User todos: enforce current-user ownership for update, complete, cancel, and delete mutations.
- [x] CRM: introduce or explicitly defer independent lead entity.
- [x] CRM: introduce custom fields or declare fixed-field scope for first commercial release.
- [x] CRM: provide scoped customer CSV export for first commercial onboarding and explicitly defer write-side bulk import until duplicate/merge rules are specified.
- [x] CRM: design bulk customer import duplicate-resolution, conflict handling, and ownership merge workflow before enabling write-side imports.
- [x] CRM: verify public-pool recovery and claim flow under role/data-scope constraints.
- [x] CRM/Web public pool: align Web admin pool list, stats, config, and claim requests with `/admin/customer/pool/*`, and bind claims to the backend current user.
- [x] AI: unify Copilot entry across Web and mobile.
- [x] AI: verify and harden MCP tool whitelist, audit, permission, and fallback behavior.
- [x] Mobile: verify UniApp core pages and API mapping.
- [x] Mobile: define native app packaging and device capability scope.

## Lane 3: Release Hardening

- [x] Run backend unit/integration suite.
- [x] Run frontend typecheck/build.
- [x] Run UniApp API mapping and build/verify script.
- [x] Add or run E2E journeys for login, OA, CRM, AI, mobile, and admin.
- [x] Run deployment smoke checks.
- [x] Complete release checklist.
- [x] Write operator/customer acceptance notes.

## Current First Development Batch

Batch objective: make PR #6 or successor branch testable and commercially safe to continue.

Acceptance:

- `BigDecimalAuditTest` passes.
- `CustomerPoolServiceTest` passes.
- `bash scripts/verify-local.sh` reaches backend, Web, and UniApp gates.
- GitNexus `detect-changes` shows understood affected processes.
- No generated static bundle files are used as source evidence.

Status: completed on the active main worktree; still pending for PR #6 or any successor delivery branch until rebased/ported and re-verified.

## Current Second Development Batch

Batch objective: harden the existing organization invitation backend so member onboarding is not a transferable-code flow.

Acceptance:

- `OrgInviteServiceImplTest` rejects non-future explicit expirations.
- `OrgInviteServiceImplTest` rejects blank invite codes before user lookup.
- `OrgInviteServiceImplTest` rejects mismatched invite recipients without mutating user roles, department, or invite status.
- Targeted backend tests and `bash scripts/verify-local.sh` pass.

Status: completed on the active main worktree; enterprise bootstrap and onboarding UI are now covered by the third and fourth development batches.

## Current Third Development Batch

Batch objective: add a commercial founder registration entry that bootstraps a company boundary without introducing a full SaaS tenant schema.

Acceptance:

- Web registration form requires `companyName` and sends it to `/auth/register`.
- `/auth/register` creates a root `SysDept` for `companyName` when provided.
- The registered founder user is bound to the newly created company root department.
- Duplicate root company names are rejected before department creation.
- `SysDeptServiceImplTest`, management API compile, frontend typecheck, OpenSpec validation, and fast verification pass.

Status: completed on the active main worktree; full tenant isolation with physical `tenant_id` columns remains a deferred architecture item.

## Current Fourth Development Batch

Batch objective: expose the organization invitation backend as a commercial onboarding flow in the Web admin UI.

Acceptance:

- Administrators can open `/org/invite`, list invitations, filter by status, create invitations with recipient, department, roles, and future expiry, copy invite links, and revoke pending invitations.
- Invited users can open `/org/invite/accept?code=...`, accept the code while logged in, and refresh their permissions after successful acceptance.
- The database menu tree includes `成员邀请` under `组织管理` through a Flyway migration.
- Frontend typecheck, OpenSpec validation, local verification, and GitNexus refresh pass after the change.

Status: completed on the active main worktree; frontend typecheck, OpenSpec validation, local verification, and GitNexus refresh passed.

## Current Fifth Development Batch

Batch objective: start closing high-value business data-permission gaps by protecting payment request paging.

Acceptance:

- `PaymentRequestMapper` exposes a scoped paging method with `@DataScope(allianceAlias = "related_alliance_id")`.
- `PaymentService.pagePaymentRequests` uses the scoped mapper instead of plain `selectPage`.
- `PaymentServiceUpdatePayStatusTest` locks the mapper choice so future changes cannot silently bypass data permission.
- Targeted Maven tests and OpenSpec validation pass.

Status: completed on the active main worktree; broader mapper coverage has since advanced to commission and project paging, with receivable lists still pending.

## Current Sixth Development Batch

Batch objective: extend high-value business data-permission coverage to commission paging.

Acceptance:

- `CommissionMapper` exposes a scoped paging method with `@DataScope(allianceAlias = "alliance_id")`.
- `CommissionService.pageCommissions` uses the scoped mapper instead of plain `selectPage`.
- `CommissionServiceAutoSettlementTest` locks the mapper choice so future changes cannot silently bypass data permission.
- Targeted Maven tests, OpenSpec validation, local verification, and GitNexus refresh pass.

Status: completed on the active main worktree; targeted Maven tests, OpenSpec validation, local verification, and GitNexus refresh passed. Project paging coverage is tracked by the seventh development batch.

## Current Seventh Development Batch

Batch objective: extend high-value business data-permission coverage to project paging without reusing the customer-project `projectAlias` rule incorrectly.

Acceptance:

- `DataScope` distinguishes customer-project relation filtering from direct project contact filtering.
- `DataPermissionInterceptor` filters resident project queries by the configured project contact field.
- `ProjectMapper` exposes a scoped paging method with `@DataScope(projectContactAlias = "contact_person")`.
- `ProjectService.pageProjects` uses the scoped mapper instead of plain `selectPage`.
- `DataPermissionInterceptorTest` and `ProjectServiceTest` lock the new scope behavior and mapper choice.
- Targeted Maven tests and OpenSpec validation pass.

Status: completed on the active main worktree; targeted Maven tests, OpenSpec validation, local verification, and GitNexus refresh passed.

## Current Ninth Development Batch

Batch objective: make administrator-facing data-permission configuration auditable from role management.

Acceptance:

- Role management displays each role's configured data scope in the table.
- Role create/edit continues to support all existing data-scope values and custom department selection.
- Custom department data scope cannot be submitted without at least one department selected.
- Frontend typecheck and OpenSpec validation pass.

Status: completed on the active main worktree; frontend typecheck and OpenSpec validation passed.

## Current Eighth Development Batch

Batch objective: extend high-value business data-permission coverage to receivable plan paging through the stable deal/customer/project/alliance relationship.

Acceptance:

- `DataScope` supports a `dealAlias` dimension for records that only hold a `customer_deal` foreign key.
- `DataPermissionInterceptor` filters deal-linked records for resident, channel, and alliance-manager roles.
- `ReceivablePlanMapper` exposes a scoped paging method with `@DataScope(dealAlias = "deal_id")`.
- `ReceivableService.pagePlans` uses the scoped mapper instead of plain `selectPage`.
- `DataPermissionInterceptorTest` and `ReceivableServiceTest` lock the new scope behavior and mapper choice.
- Targeted Maven tests, OpenSpec validation, local verification, and GitNexus refresh pass.

Status: completed on the active main worktree; targeted Maven tests, OpenSpec validation, local verification, and GitNexus refresh passed.

## Current Tenth Development Batch

Batch objective: align backend error-code responses with Web and UniApp request handling so validation/auth/conflict failures are client-actionable.

Acceptance:

- `BizErrorCode` includes the commercial client dictionary for 400, 401, 403, 409, and 500.
- `GlobalExceptionHandler` returns non-empty fallback messages for bad-request and business fallback exceptions.
- Realty domain exception handling uses the shared backend dictionary instead of raw numeric literals.
- Web request handling treats `401` as session expiry, preserves backend `message`, and falls back to a local error-code dictionary.
- UniApp request handling accepts backend `message`, keeps legacy `msg` compatibility, and uses the same local fallback dictionary.
- Targeted backend tests, frontend typecheck, UniApp verification, OpenSpec validation, diff check, and local verification pass.

Status: completed on the active main worktree; targeted Maven tests, frontend typecheck, UniApp verification, OpenSpec validation, realty compile, diff check, and local verification passed.

## Current Eleventh Development Batch

Batch objective: make CI/CD execute the commercial delivery verification gates that were previously only reliable locally.

Acceptance:

- CI backend job runs Maven verification from the repository root with MySQL and Redis services.
- CI Web job installs dependencies with `npm ci`, runs `npm run typecheck`, and builds production assets.
- CI UniApp job installs dependencies with `npm ci` and runs `npm run verify`.
- CD release job runs Web typecheck/build, UniApp verify, and backend Maven verification before Docker image push.
- Workflow paths no longer assume an extra nested `pengcheng-admin/` directory after checkout.
- YAML parses, frontend build, UniApp verify, diff check, OpenSpec validation, and full local verification pass.

Status: completed on the active main worktree; YAML parse, frontend build, UniApp verification, diff check, OpenSpec validation, and `bash scripts/verify-local.sh --full` passed.

## Current Twelfth Development Batch

Batch objective: close the first verified OA mobile approval defect found during code-level OA loop scanning.

Acceptance:

- App approval detail maps leave, compensate, and commission raw statuses to the unified mobile detail status contract.
- Approved or rejected simple approval detail records cannot keep the UniApp approval action bar visible.
- Approval requests missing an explicit `approved` decision return `400` before any approval mutation is executed.
- Targeted App API controller tests, UniApp verification, OpenSpec validation, diff check, local verification, and GitNexus refresh pass.

Status: completed on the active main worktree; targeted App API controller tests, UniApp verification, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks passed.

## Current Thirteenth Development Batch

Batch objective: close the mobile attendance contract gap found during OA loop scanning.

Acceptance:

- UniApp GPS clock uses the shared `clockAttendance` helper and `/api/app/attendance/clock`.
- Unsupported attendance photo-upload UI and the legacy `/api/attendance/clock` multipart path are removed until backend persistence exists.
- `AppAttendanceController` rejects missing/unsupported clock types and blank/malformed sign QR codes with `400` before mutation.
- UniApp API verification fails future App-domain routes that omit the `/api/app` prefix.
- Targeted App API controller tests, UniApp verification, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks pass.

Status: completed on the active main worktree; targeted App API controller tests, UniApp verification, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks passed.

## Current Fourteenth Development Batch

Batch objective: close the user notice read-state gap found during OA notification loop scanning.

Acceptance:

- `/api/sys/notice/my` returns `readFlag` and `readStatus` from `sys_user_notice` for the current user.
- `isRead` filters against the current user's read state, not just global notice publish status.
- Missing user-notice relation rows are treated as unread in lists/counts and are inserted as read when the user opens a notice.
- `SysNoticeServiceImplTest`, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks pass.

Status: completed on the active main worktree; message module tests, UniApp verification, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks passed.

## Current Fifteenth Development Batch

Batch objective: close the user todo owner-boundary gap found during OA todo and meeting loop scanning.

Acceptance:

- `/todo/update` and `/todo/{id}` pass the current login user into the todo service before mutation.
- Todo update, complete, cancel, and delete reject foreign todos with `403`.
- Todo update, complete, cancel, and delete reject missing todo IDs with `400`.
- Todo update cannot move a todo to another `userId` supplied by the request body.
- `TodoServiceTest`, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks pass.

Status: completed on the active main worktree; TodoService tests, Admin API compile, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks passed.

## Current Sixteenth Development Batch

Batch objective: close the CRM public-pool Web/API contract gap found during CRM loop scanning.

Acceptance:

- Customer public-pool list, stats, config load, config save, and claim requests use `/admin/customer/pool/*`.
- Web config save uses the backend-supported method for `/admin/customer/pool/config`.
- `CustomerController.claimFromPublicPool` resolves the claimant from the current backend login session instead of trusting client-supplied `userId`.
- Batch claim accepts both `customerIds` and single `customerId`, and rejects blank claim payloads before service mutation.
- Frontend typecheck, Admin API compile, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks pass.

Status: completed on the active main worktree; frontend typecheck, Admin API compile, stale-path scan, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks passed.

## Current Seventeenth Development Batch

Batch objective: close the first commercial customer data export gap without opening unsafe write-side import paths.

Acceptance:

- Web customer management exposes a CSV export action using the active customer filters.
- `/admin/customer/export` uses the same `realty:customer:list` permission and scoped customer mapper path as list queries.
- Exported CSV includes only masked customer and agent phone values and correctly escapes CSV text fields.
- Bulk customer import remains explicitly deferred until duplicate resolution, conflict handling, and ownership merge rules are specified.
- `CustomerServiceTest`, Web typecheck, Admin API compile, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks pass.

Status: completed on the active main worktree; CustomerService tests, Web typecheck, Admin API compile, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks passed.

## Current Eighteenth Development Batch

Batch objective: harden AI MCP tool operations so commercial deployments do not expose unpermissioned or unaudited tool execution.

Acceptance:

- `McpToolRegistry` registers only explicitly allowlisted MCP tools and rejects unknown enable/disable requests.
- `/mcp/tools` list requires `ai:mcp:list`, execution requires `ai:mcp:execute`, and enable/disable requires `ai:mcp:manage`.
- MCP execution writes AI tool audit success/failure records with user, roles, tool name, intent, latency, and outcome summaries.
- MCP execution operation logs do not persist raw request or response payloads.
- Web MCP tool controls reflect execute/manage permissions.
- `McpToolRegistryTest`, `McpServerControllerSecurityTest`, Web typecheck, Admin API compile, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks pass.

Status: completed on the active main worktree; MCP registry tests, MCP controller security tests, Web typecheck, Admin API compile, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks passed.

## Current Nineteenth Development Batch

Batch objective: unify the AI Copilot entry contract across Web admin and mobile App clients while preserving the existing orchestrator path.

Acceptance:

- Web `/admin/ai/chat` sync and stream endpoints require the same `ai:chat:list` permission as the AI assistant menu.
- Web and App AI chat responses both include `content`, `reply`, `conversationId`, `displayType`, `routedAgent`, and `structuredData`.
- Web and UniApp clients prefer `content` while keeping backward compatibility with `reply`.
- Both clients continue to route through `AgentOrchestratorService` with their existing scenes: `ADMIN` for Web and `APP` for mobile.
- `AiChatControllerSecurityTest`, `AppAiControllerTest`, Web typecheck, UniApp verify, Admin/App API compile, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks pass.

Status: completed on the active main worktree; AI Chat controller tests, App AI controller tests, Web typecheck, UniApp verification, Admin/App API compile, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks passed.

## Current Twentieth Development Batch

Batch objective: make UniApp core page registration, local navigation, backend workbench entries, and App API mapping directly verifiable.

Acceptance:

- `pages.json` registered pages and tabBar entries continue to point at existing `.vue` page files.
- Local UniApp `/pages/...` navigation literals are checked against `pages.json`.
- Backend `AppWorkbenchController` quick-entry paths are checked against `pages.json`.
- The backend workbench "到访录入" shortcut points to the registered customer detail visit action instead of a missing `pages/customer/visit` page.
- App API mapping verification still reports no missing backend App-domain routes.
- `AppWorkbenchControllerTest`, UniApp verification, App API compile, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks pass.

Status: completed on the active main worktree; App workbench shortcut tests, UniApp navigation/API verification, App API compile, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks passed.

## Current Twenty-First Development Batch

Batch objective: define the first commercial mobile packaging target and keep device capabilities aligned with actual UniApp usage.

Acceptance:

- `pengcheng-uniapp/native-capabilities.json` declares the first-release mobile target, allowed Uni device APIs, WeChat private infos, Android permissions, hardware features, and deferred native capabilities.
- `manifest.json` contains only the declared Android permissions/features and declares `getLocation` instead of unused WeChat private infos.
- `npm run verify` fails if UniApp code uses undeclared device APIs or if `manifest.json` drifts from the native capability scope.
- OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks pass.

Status: completed on the active main worktree; UniApp native capability verification, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks passed.

## Current Twenty-Second Development Batch

Batch objective: close CRM first-release scope ambiguity for independent leads, custom fields, and write-side bulk customer import.

Acceptance:

- `openspec/changes/commercial-delivery/crm-first-release-scope.json` declares independent CRM lead entity as deferred and maps first-release lead handling to the existing customer lifecycle.
- The same scope declares fixed customer fields for the first commercial release and lists the required work before dynamic custom fields can be enabled.
- Bulk customer import remains write-disabled and has specified staging, duplicate-resolution, conflict-handling, ownership-merge, audit, and test requirements before enablement.
- `scripts/verify-crm-release-scope.js` fails if production code introduces independent lead/clue modules, dynamic CRM field modules, or customer write-import endpoints without changing the scope.
- CRM scope verification, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks pass.

Status: completed on the active main worktree; CRM scope verification, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks passed.

## Current Twenty-Third Development Batch

Batch objective: make the OA commercial journey evidence executable for attendance, leave/compensate, todo, meeting, notification, and approval.

Acceptance:

- `openspec/changes/commercial-delivery/oa-journey-matrix.json` lists required backend, frontend, test, and UniApp API-helper evidence for all six OA journeys.
- `scripts/verify-oa-journeys.js` fails when a required journey artifact or UniApp helper disappears.
- App leave/compensate endpoints reject null request bodies before login lookup, and leave-list rejects unsupported type or invalid pagination before mapper access.
- `AppLeaveControllerTest`, OA journey verification, UniApp verification, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks pass.

Status: completed on the active main worktree; App leave controller tests, OA journey verification, UniApp verification, OpenSpec validation, diff check, local verification, GitNexus refresh, and MCP knowledge-graph checks passed.

## Current Twenty-Fourth Development Batch

Batch objective: harden the commercial release gate and make operator/customer acceptance evidence explicit before further delivery work.

Acceptance:

- `scripts/release-check.sh` runs the full local verification gate, OpenSpec strict validation, deployment script syntax checks, and Docker Compose static config smoke without forcing network dependency installation.
- `scripts/deploy-cloud.sh` resolves paths from the repository root and supports both `docker compose` and legacy `docker-compose`.
- `scripts/deploy-miniprogram.sh` resolves the UniApp project from the repository root and can create its log directory before the first log write.
- `openspec/changes/commercial-delivery/release-readiness.json` declares release gates, login/OA/CRM/AI/mobile/admin acceptance journeys, and known remaining risks.
- `doc/COMMERCIAL-RELEASE-ACCEPTANCE.md` gives operator and customer acceptance notes plus first-release deferred scope.
- `scripts/verify-release-readiness.js` fails if the readiness matrix, acceptance document, release gates, journeys, or risk declarations drift.
- Full release gate, OpenSpec validation, deployment smoke checks, GitNexus refresh, and MCP knowledge-graph checks pass.

Status: completed on the active main worktree; `bash scripts/release-check.sh` passed outside the sandbox after the sandbox blocked WebSocket port binding, and the command completed backend tests, Web typecheck/build, UniApp verification, OpenSpec strict validation, deployment script syntax checks, and Docker Compose static config smoke. Docker Compose reported only the existing obsolete `version` attribute warning.

## Current Twenty-Fifth Development Batch

Batch objective: remove the known PR #6 payment/public-pool blocker in the isolated PR worktree before any merge attempt.

Acceptance:

- The PR #6 worktree at `/private/tmp/pengcheng-admin-gitnexus-pr6` removes remaining `Double amount` payment/refund entry points from `PaymentService` and `AlipayService`.
- `PaymentService` keeps configurable tolerance through `PayProperties.toleranceAmount` and no longer contains a hard-coded `new BigDecimal("0.01")` tolerance expression.
- `CustomerPoolServiceTest` exercises the real `CustomerPoolLock` wrapper and verifies the update-wrapper based claim path instead of bypassing claim logic through an unstubbed lock mock.
- Targeted PR #6 tests pass for `BigDecimalAuditTest`, `CustomerPoolServiceTest`, `PaymentServiceUpdatePayStatusTest`, and `WechatPayServiceMoneyConversionTest`.
- The PR #6 worktree is re-indexed by GitNexus and `detect_changes(scope="all")` is reviewed.

Status: completed in the isolated PR #6 worktree; targeted Maven tests passed, `git diff --check` passed, GitNexus re-indexed the worktree with `21,020 nodes | 43,473 edges | 797 clusters | 300 flows`, and MCP `detect_changes` reported `changed_files=4`, `changed_count=17`, `affected_count=0`, `risk_level=low`. A read-only merge-tree check against the committed `main` base did not surface conflict markers, but the actual PR merge remains pending because the active main worktree still contains the uncommitted commercial-delivery batch stack.

## Current Twenty-Sixth Development Batch

Batch objective: integrate PR #6 onto the commercial-delivery checkpoint and verify the successor branch as the release candidate.

Acceptance:

- `claude/strange-jang-d30e1a` is merged into `codex/commercial-delivery-pr6-integration` from checkpoint commit `1ae8719`.
- Conflict markers are cleared and resolved files preserve the stricter commercial delivery gates, permission checks, BigDecimal payment handling, scoped mapper behavior, AI/MCP audit rules, Web request contract, UniApp route/API mappings, and generated static build output.
- `AppAiControllerTest` is updated for the current `AgentOrchestratorService` constructor.
- `bash scripts/release-check.sh` passes on the integration worktree.
- GitNexus re-indexes `/private/tmp/pengcheng-admin-pr6-integration` and `detect-changes --scope all` is reviewed.
- The verified branch is pushed to a reachable remote, or the publication blocker is recorded.

Status: completed on the integration worktree; release-check passed, OpenSpec strict validation passed, GitNexus final force-analysis observations are around `21.8k nodes | 44.9k edges | 850 clusters | 300 flows`, and `detect-changes --scope all --repo /private/tmp/pengcheng-admin-pr6-integration` reported `399 files`, `2617 symbols`, `164 affected processes`, and `risk_level=critical` before commit. After commit, GitNexus status is up to date and `detect-changes --scope all` reports no pending changes. The branch was pushed to `new-origin/codex/commercial-delivery-pr6-integration`; PR creation is manual-required because local `gh` auth is invalid and the GitHub connector returned 403. The critical risk level is expected for the broad PR #6 integration and generated static bundle refresh, and is accepted only together with the full green release gate.
