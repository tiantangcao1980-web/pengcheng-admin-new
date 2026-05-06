# Commercial Delivery Delta

## ADDED Requirements

### Requirement: Knowledge Graph Must Be Trusted Before Development

The system SHALL require a fresh GitNexus index before commercial-delivery development begins on any branch.

#### Scenario: Generated static assets are present

- **GIVEN** the repository contains `pengcheng-starter/src/main/resources/static/`
- **WHEN** GitNexus indexes the project
- **THEN** generated frontend bundle files SHALL be excluded
- **AND** GitNexus route/module analysis SHALL be based on source files rather than bundled assets.

#### Scenario: A delivery branch changes code

- **GIVEN** a branch or PR changes source code
- **WHEN** development or review begins
- **THEN** GitNexus SHALL be re-indexed for that branch
- **AND** `detect-changes` SHALL be run before risk is declared.

### Requirement: Specification Must Precede Feature Development

The system SHALL not begin new commercial feature work until an OpenSpec task exists with acceptance criteria and verification gates.

#### Scenario: A new product loop is implemented

- **GIVEN** a developer starts a new product-loop change
- **WHEN** code changes are planned
- **THEN** the corresponding OpenSpec task SHALL identify the product loop, code evidence, acceptance scenarios, and verification commands.

### Requirement: Commercial MVP Must Deliver Five Closed Loops

The commercial MVP SHALL cover account/organization, OA, CRM, AI assistant, and mobile office loops.

#### Scenario: MVP readiness is reviewed

- **GIVEN** a release candidate exists
- **WHEN** MVP readiness is evaluated
- **THEN** each loop SHALL be classified as complete, partial, or deferred
- **AND** each classification SHALL cite code evidence and test evidence.

### Requirement: Enterprise Registration Must Bootstrap A Company Boundary

Commercial web registration SHALL be able to create a company root boundary and bind the founder account to that boundary.

#### Scenario: A founder registers from the web registration page

- **GIVEN** registration is enabled
- **WHEN** the founder submits username, password, and company name
- **THEN** a root department SHALL be created for the company
- **AND** the founder account SHALL reference that department as its organization boundary.

#### Scenario: A duplicate company root is submitted

- **GIVEN** a root department already exists for a company name
- **WHEN** another registration attempts to create the same company root name
- **THEN** the bootstrap operation SHALL be rejected.

### Requirement: Organization Invitations Must Be Bound To Recipients

Organization invitation acceptance SHALL prove the current user matches the invited email or phone before applying department and role changes.

#### Scenario: A mismatched user attempts to accept an invitation

- **GIVEN** an invitation contains an email or phone recipient
- **WHEN** a different logged-in user submits the invitation code
- **THEN** the operation SHALL be rejected
- **AND** no department, role, or invite status mutation SHALL be persisted.

#### Scenario: An administrator creates an invitation

- **GIVEN** an invitation is created with an explicit expiration time
- **WHEN** the expiration time is not in the future
- **THEN** the operation SHALL be rejected.

#### Scenario: An administrator manages invitations from the Web admin UI

- **GIVEN** an administrator has organization management permission
- **WHEN** they open the member invitation page
- **THEN** they SHALL be able to list invitations, filter by status, create a recipient-bound invitation, copy an invitation link, and revoke a pending invitation.

#### Scenario: An invited member accepts an invitation link

- **GIVEN** a logged-in user opens an invitation acceptance link
- **WHEN** the invitation code matches the logged-in user's email or phone
- **THEN** the system SHALL apply the invitation department and role grants
- **AND** the Web client SHALL refresh the user's permissions after acceptance.

### Requirement: Payment Money Logic Must Be Decimal-Safe

Payment and finance code SHALL avoid floating-point amount types in business logic and exposed payment DTOs.

#### Scenario: Payment audit tests run

- **GIVEN** payment audit tests scan payment code
- **WHEN** `BigDecimalAuditTest` runs
- **THEN** no payment amount field or method argument SHALL use `Double` or `float`
- **AND** payment tolerance SHALL be configuration-driven rather than hard-coded.

### Requirement: High-Value Business Lists Must Enforce Data Permission

Commercial business list endpoints SHALL use scoped mapper methods or equivalent filters when records contain organization, alliance, customer, project, or payment-sensitive data.

#### Scenario: Payment request paging is queried

- **GIVEN** a user opens the payment request list
- **WHEN** `PaymentService.pagePaymentRequests` queries payment requests
- **THEN** the query SHALL use a `@DataScope` protected mapper method
- **AND** it SHALL not bypass the data-permission interceptor through plain `selectPage`.

#### Scenario: Commission paging is queried

- **GIVEN** a user opens the commission list
- **WHEN** `CommissionService.pageCommissions` queries commission records
- **THEN** the query SHALL use a `@DataScope` protected mapper method
- **AND** it SHALL not bypass the data-permission interceptor through plain `selectPage`.

#### Scenario: Project paging is queried

- **GIVEN** a user opens the project list
- **WHEN** `ProjectService.pageProjects` queries project records
- **THEN** the query SHALL use a `@DataScope` protected mapper method
- **AND** resident users SHALL be filtered by the project's configured contact person field
- **AND** the implementation SHALL not reuse the customer-project relation alias as a direct project ID filter.

#### Scenario: Receivable plan paging is queried

- **GIVEN** a user opens the receivable plan list
- **WHEN** `ReceivableService.pagePlans` queries receivable plans
- **THEN** the query SHALL use a `@DataScope` protected mapper method
- **AND** records that only hold a deal ID SHALL be filtered through customer-deal, customer, project, and alliance relationships
- **AND** it SHALL not bypass the data-permission interceptor through plain `selectPage`.

#### Scenario: Administrator configures role data scope

- **GIVEN** an administrator opens role management
- **WHEN** they review or edit a role
- **THEN** the current role data scope SHALL be visible
- **AND** custom department scope SHALL require at least one selected department before submission.

### Requirement: Error Codes Must Be Shared Across Backend And Clients

Backend exception handling and client request wrappers SHALL use a shared numeric error-code contract for validation, authorization, conflict, and server failure responses.

#### Scenario: Backend exception handling returns a client-actionable code

- **GIVEN** a backend exception is handled by global or realty exception advice
- **WHEN** the response is returned to Web or UniApp clients
- **THEN** the response SHALL contain a numeric `code`
- **AND** validation errors SHALL map to `400`
- **AND** authentication errors SHALL map to `401`
- **AND** authorization errors SHALL map to `403`
- **AND** business conflicts SHALL map to `409`
- **AND** server or business fallback errors SHALL map to `500` with a non-empty message.

#### Scenario: Web admin receives a backend error

- **GIVEN** the Web admin request wrapper receives a non-success backend `code`
- **WHEN** the code is `401`
- **THEN** it SHALL clear the user session and redirect to login
- **AND** for other non-success codes it SHALL show the backend `message` when present
- **AND** it SHALL fall back to the local error-code dictionary when the backend message is absent.

#### Scenario: UniApp receives a backend error

- **GIVEN** the UniApp request wrapper receives a non-success backend `code`
- **WHEN** the backend returns either `message` or legacy `msg`
- **THEN** the client SHALL surface the available backend message
- **AND** it SHALL use the shared local error-code dictionary when both message fields are absent.

### Requirement: Public Pool Claim Must Preserve Data Integrity

Customer public-pool claim logic SHALL only allow public-pool customers to be claimed and SHALL record the expected ownership/protection side effects.

#### Scenario: A user claims a public-pool customer

- **GIVEN** a customer is in the public pool
- **WHEN** a user claims the customer
- **THEN** the customer SHALL move to the user's private pool
- **AND** protection metadata and event log SHALL be updated as tested.

#### Scenario: A user claims a non-public-pool customer

- **GIVEN** a customer is not in the public pool
- **WHEN** a user attempts to claim the customer
- **THEN** the operation SHALL be rejected.

#### Scenario: Web admin manages the public pool

- **GIVEN** an administrator opens the Web public-pool page
- **WHEN** the page loads public-pool list, stats, config, or submits a claim
- **THEN** every request SHALL use the real `/admin/customer/pool/*` backend contract
- **AND** recycle config saves SHALL use the backend's supported HTTP method
- **AND** claimed customers SHALL be assigned to the current logged-in backend user rather than a client-supplied user ID.

### Requirement: Customer Export Must Respect Data Permission And Privacy

Customer export for the first commercial release SHALL export the current filtered customer list through the same data-permission boundary as the customer list and SHALL not expose raw phone numbers.

#### Scenario: An administrator exports customer search results

- **GIVEN** a Web administrator opens the customer management page and applies customer filters
- **WHEN** they export the customer list
- **THEN** the Web client SHALL request `/admin/customer/export` with the active filters
- **AND** the backend SHALL query customers through a `@DataScope` protected list method.

#### Scenario: Exported customer data is opened outside the system

- **GIVEN** customer records contain raw customer and agent phone numbers
- **WHEN** the CSV export is generated
- **THEN** only masked customer and agent phone values SHALL be written
- **AND** the CSV SHALL escape commas, quotes, and line breaks in exported text fields.

#### Scenario: Bulk customer import is considered for release

- **GIVEN** imported customer rows can duplicate protected customer records or conflict with public/private pool ownership
- **WHEN** the first commercial release scope is finalized
- **THEN** write-side bulk customer import SHALL remain deferred until duplicate detection, conflict resolution, and merge ownership rules are specified and tested.

### Requirement: CRM First Release Scope Must Be Explicit And Verified

The first commercial CRM release SHALL use the existing customer lifecycle as its lead/customer model, fixed CRM fields, and disabled write-side bulk import until the deferred capabilities have explicit implementation and test contracts.

#### Scenario: Independent lead entity is reviewed

- **GIVEN** CRM lead management is in scope discussions
- **WHEN** the first commercial release scope is validated
- **THEN** independent lead or clue modules SHALL remain deferred
- **AND** lead-like work SHALL be represented by the existing customer lifecycle and public/private pool ownership model
- **AND** verification SHALL fail if production code introduces `Lead` or `Clue` modules without updating the scope.

#### Scenario: CRM custom fields are reviewed

- **GIVEN** customers, visits, deals, projects, alliances, commissions, payments, and receivables use fixed domain fields
- **WHEN** the first commercial release scope is validated
- **THEN** dynamic custom fields SHALL remain deferred
- **AND** fixed customer fields SHALL be declared in `crm-first-release-scope.json`
- **AND** verification SHALL fail if production code introduces dynamic CRM field schema modules without updating the scope.

#### Scenario: Bulk customer import is reviewed

- **GIVEN** write-side customer import can create duplicates or change public/private ownership
- **WHEN** commercial readiness is validated
- **THEN** write-side customer import endpoints SHALL remain disabled
- **AND** duplicate resolution, conflict handling, ownership merge workflow, audit, rollback, and test requirements SHALL be specified before enablement
- **AND** verification SHALL fail if customer import write endpoints are added without changing the scope.

### Requirement: AI MCP Tools Must Be Whitelisted Permissioned And Audited

AI MCP tool management and execution SHALL expose only explicitly approved tools, require operation-specific permissions, and write audit records without persisting raw tool payloads in operation logs.

#### Scenario: MCP tools are registered at startup

- **GIVEN** Spring discovers MCP tool beans
- **WHEN** the MCP tool registry is constructed
- **THEN** only tools present in the explicit allowlist SHALL be registered
- **AND** unknown tool beans SHALL not be executable through `/mcp/tools/{name}/execute`.

#### Scenario: A Web administrator manages MCP tools

- **GIVEN** a user opens the Web MCP tools page
- **WHEN** the page lists, executes, enables, or disables a tool
- **THEN** list requests SHALL require `ai:mcp:list`
- **AND** execute requests SHALL require `ai:mcp:execute`
- **AND** enable and disable requests SHALL require `ai:mcp:manage`.

#### Scenario: An MCP tool is executed

- **GIVEN** an authorized user executes an MCP tool
- **WHEN** the tool succeeds or fails
- **THEN** an AI tool audit record SHALL be written with user, roles, tool name, intent, latency, and outcome
- **AND** the operation log SHALL not save raw request or response payloads for the execution endpoint.

### Requirement: AI Copilot Entry Must Be Consistent Across Web And Mobile

Web admin and mobile App AI assistant entries SHALL use the same orchestrated Copilot response contract while preserving scene-specific authorization and UI behavior.

#### Scenario: A Web administrator opens AI Copilot

- **GIVEN** the Web AI assistant menu grants `ai:chat:list`
- **WHEN** the Web client sends a sync or stream chat request to `/admin/ai/chat`
- **THEN** the backend endpoint SHALL require `ai:chat:list`
- **AND** the request SHALL route through `AgentOrchestratorService` with scene `ADMIN`.

#### Scenario: A mobile user opens AI Copilot

- **GIVEN** the mobile workbench links to `/pages/ai/chat`
- **WHEN** the UniApp page sends a chat request to `/api/app/ai/chat`
- **THEN** the request SHALL route through `AgentOrchestratorService` with scene `APP`
- **AND** the response SHALL contain both `content` and `reply` aliases for the same assistant text.

#### Scenario: Copilot clients render a response

- **GIVEN** either Web or mobile receives a successful AI chat response
- **WHEN** the client reads the assistant text
- **THEN** it SHALL prefer `content`
- **AND** it SHALL keep backward compatibility with `reply`
- **AND** the response SHALL also expose `conversationId`, `displayType`, `routedAgent`, and `structuredData` when available.

### Requirement: Verification Gates Must Cover The Objective

The delivery process SHALL not rely on proxy signals alone.

#### Scenario: Tests pass but a requirement is uncovered

- **GIVEN** a verification command passes
- **WHEN** a requirement is not covered by that command
- **THEN** the requirement SHALL remain incomplete until direct evidence is collected or residual risk is explicitly accepted.

### Requirement: Commercial Release Readiness Must Be Evidence-Based

The commercial release candidate SHALL have a machine-readable readiness matrix, customer/operator acceptance notes, local release gates, deployment smoke checks, and GitNexus change-impact evidence before it is represented as ready for customer trial.

#### Scenario: Release readiness is verified

- **GIVEN** a release candidate is prepared
- **WHEN** local verification runs
- **THEN** `release-readiness.json` SHALL declare the required release gates
- **AND** it SHALL include acceptance journeys for login, OA, CRM, AI, mobile, and admin operations
- **AND** it SHALL declare remaining branch, live-environment, deferred CRM, and deferred SaaS tenant risks.

#### Scenario: Customer and operator acceptance is reviewed

- **GIVEN** a release candidate has passed automated gates
- **WHEN** a customer or operator reviews acceptance scope
- **THEN** `doc/COMMERCIAL-RELEASE-ACCEPTANCE.md` SHALL state the release conclusion, gate commands, operator checks, customer journeys, and first-release deferred items.

#### Scenario: Deployment smoke checks run

- **GIVEN** deployment scripts and Docker Compose descriptors exist
- **WHEN** `bash scripts/release-check.sh` runs
- **THEN** the full local verification gate SHALL pass
- **AND** OpenSpec strict validation SHALL pass
- **AND** cloud and mini-program deployment scripts SHALL pass shell syntax checks
- **AND** Docker Compose descriptors SHALL pass static configuration validation when Docker Compose is available.

### Requirement: CI/CD Must Enforce Backend Web And UniApp Gates

Continuous integration and release workflows SHALL execute the same commercial delivery gate categories as local verification.

#### Scenario: A pull request or protected branch push runs CI

- **GIVEN** code is pushed to `main`, `develop`, or a pull request targeting `main`
- **WHEN** GitHub Actions CI runs
- **THEN** backend Maven verification SHALL execute from the repository root
- **AND** Web dependencies SHALL install with `npm ci`
- **AND** Web typecheck SHALL run with the repository's real `typecheck` script
- **AND** Web production build SHALL run
- **AND** UniApp dependencies SHALL install with `npm ci`
- **AND** UniApp project/API verification SHALL run.

#### Scenario: A Docker release is built

- **GIVEN** a release tag or manual release dispatch starts CD
- **WHEN** the Docker image is built
- **THEN** Web typecheck/build, UniApp verification, and backend Maven verification SHALL pass before image push
- **AND** the Docker build context SHALL be the checked-out repository root.

### Requirement: Mobile Approval Detail Must Use Unified Actionable Status

App approval detail responses SHALL expose the same mobile status contract for leave, compensate, payment, and commission approvals.

#### Scenario: A finished simple approval is opened on mobile

- **GIVEN** a leave, compensate, or commission approval has a raw domain status of approved or rejected
- **WHEN** the UniApp approval detail page loads the App approval detail endpoint
- **THEN** the backend SHALL return unified detail status `3` for approved or `4` for rejected
- **AND** the mobile approval action bar SHALL not be shown.

#### Scenario: Approval result is missing

- **GIVEN** a mobile approval request omits the `approved` decision field
- **WHEN** the App approval endpoint handles the request
- **THEN** it SHALL return error code `400` with a non-empty validation message
- **AND** no approval mutation SHALL be executed.

### Requirement: OA Journeys Must Have Executable Evidence

The commercial OA loop SHALL maintain executable evidence for attendance, leave/compensate, todo, meeting, notification, and approval journeys across backend code, frontend/mobile entry points, and tests.

#### Scenario: OA journey matrix is verified

- **GIVEN** the first commercial release includes OA journeys
- **WHEN** local verification runs
- **THEN** `oa-journey-matrix.json` SHALL include attendance, leave/compensate, todo, meeting, notification, and approval
- **AND** each journey SHALL cite backend artifacts, frontend or mobile artifacts, and test evidence
- **AND** required UniApp API helpers SHALL be verified where mobile pages depend on App APIs.

#### Scenario: App leave or compensate request is malformed

- **GIVEN** a mobile user submits a leave or compensate request
- **WHEN** the request body is missing
- **THEN** the App endpoint SHALL return error code `400`
- **AND** it SHALL not read login state or mutate attendance services.

#### Scenario: App leave list request is malformed

- **GIVEN** a mobile user opens leave or compensate history
- **WHEN** the request uses an unsupported type or invalid pagination
- **THEN** the App endpoint SHALL return error code `400`
- **AND** it SHALL not query leave or compensate mappers.

### Requirement: Mobile Attendance Must Use The App API Contract

UniApp attendance pages SHALL use the App API contract and backend attendance endpoints SHALL reject invalid mobile parameters before any attendance mutation.

#### Scenario: A mobile user clocks in or out

- **GIVEN** the UniApp attendance clock page submits a GPS clock request
- **WHEN** the user taps the clock action
- **THEN** the request SHALL be sent through the shared App API wrapper to `/api/app/attendance/clock`
- **AND** the page SHALL not call legacy non-App attendance paths
- **AND** unsupported photo-upload UI SHALL not be shown unless the backend stores the photo as part of the attendance record.

#### Scenario: A malformed attendance request is submitted

- **GIVEN** the App attendance endpoint receives a missing or unsupported clock type, blank sign QR code, or malformed sign QR code
- **WHEN** the controller handles the request
- **THEN** it SHALL return error code `400`
- **AND** it SHALL not execute attendance or sign-in mutation logic.

#### Scenario: UniApp API mapping verification runs

- **GIVEN** a developer adds or edits a UniApp page or utility
- **WHEN** `npm run verify` runs in `pengcheng-uniapp`
- **THEN** the App API mapping check SHALL fail if App-domain business routes are hard-coded without the `/api/app` prefix.

### Requirement: Mobile Core Pages Must Have Verified Navigation And API Mapping

UniApp core pages, local navigation links, backend workbench shortcuts, and App-domain API helpers SHALL be verified together before mobile office is considered commercially ready.

#### Scenario: Mobile page registration is verified

- **GIVEN** UniApp `pages.json` defines pages and tabBar entries
- **WHEN** `npm run verify` runs in `pengcheng-uniapp`
- **THEN** every registered page SHALL resolve to an existing `.vue` file
- **AND** every tabBar page path SHALL be registered in `pages.json`.

#### Scenario: A mobile navigation target is added

- **GIVEN** a UniApp page, utility, or backend workbench shortcut contains a `/pages/...` navigation target
- **WHEN** `npm run verify` runs in `pengcheng-uniapp`
- **THEN** the target page path without query parameters SHALL exist in `pages.json`
- **AND** missing routes such as unregistered quick-entry pages SHALL fail verification.

#### Scenario: App API mapping is verified

- **GIVEN** UniApp `utils/api.js` declares App-domain API helpers
- **WHEN** the App API mapping verifier scans frontend helpers and App controllers
- **THEN** every frontend `/api/app/*` helper SHALL map to a backend App controller route
- **AND** App-domain business routes without the `/api/app` prefix SHALL fail verification.

### Requirement: Mobile Native Packaging And Device Capabilities Must Be Explicitly Scoped

The first commercial mobile release SHALL declare its target platforms and native/device capabilities in a machine-readable scope that is verified against code and packaging manifests.

#### Scenario: Native capability scope is verified

- **GIVEN** UniApp pages or utilities call device APIs such as location, scan, image selection, upload, download, or clipboard
- **WHEN** `npm run verify` runs in `pengcheng-uniapp`
- **THEN** each used device API SHALL exist in `native-capabilities.json`
- **AND** capability declarations that are no longer used SHALL fail verification.

#### Scenario: WeChat private information declarations are verified

- **GIVEN** UniApp attendance uses location APIs
- **WHEN** `manifest.json` declares WeChat `requiredPrivateInfos`
- **THEN** the declaration SHALL match the native capability scope
- **AND** unused private infos such as `chooseAddress` SHALL not remain in the commercial release manifest
- **AND** the location permission description SHALL explain attendance or sign-in usage.

#### Scenario: Native App permissions are verified

- **GIVEN** the Android App packaging manifest declares permissions or hardware features
- **WHEN** `npm run verify` runs
- **THEN** declared permissions and features SHALL exactly match `native-capabilities.json`
- **AND** broad unused permissions such as phone state, account access, Wi-Fi mutation, system settings mutation, runtime log access, or filesystem mount management SHALL be deferred until a tested feature requires them.

### Requirement: User Notices Must Preserve Read State

User-facing system notice lists SHALL expose user-specific read state consistently to Web and UniApp clients.

#### Scenario: A user opens their notice list

- **GIVEN** published notices exist and user-notice read records may or may not already exist
- **WHEN** `/api/sys/notice/my` returns the current user's notice page
- **THEN** each notice SHALL include `readFlag` and `readStatus`
- **AND** missing user-notice records SHALL be treated as unread.

#### Scenario: A user filters notices by read state

- **GIVEN** the user notice list is requested with `isRead`
- **WHEN** the backend queries notices
- **THEN** it SHALL filter by the current user's read state rather than only the notice publish status.

#### Scenario: A user reads a notice without an existing relation row

- **GIVEN** the published notice exists but the user-notice relation is missing
- **WHEN** the user marks the notice as read
- **THEN** the backend SHALL create a read relation row
- **AND** subsequent unread counts SHALL treat the notice as read.

### Requirement: User Todos Must Enforce Owner Boundary

User-facing todo mutation endpoints SHALL only mutate todos owned by the current user.

#### Scenario: A user updates their own todo

- **GIVEN** a todo belongs to the current user
- **WHEN** the user updates the todo
- **THEN** the update SHALL be persisted
- **AND** the todo owner SHALL remain the original owner even if the request body contains another `userId`.

#### Scenario: A user mutates another user's todo

- **GIVEN** a todo belongs to another user
- **WHEN** the current user attempts to update, complete, cancel, or delete the todo
- **THEN** the backend SHALL return error code `403`
- **AND** no todo mutation SHALL be persisted.

#### Scenario: A todo mutation references a missing todo

- **GIVEN** no todo exists for the supplied ID
- **WHEN** the current user attempts to update, complete, cancel, or delete the todo
- **THEN** the backend SHALL return error code `400`
- **AND** no todo mutation SHALL be persisted.

## MODIFIED Requirements

### Requirement: PRD V4.0 Is Planning Input, Not Completion Evidence

`doc/PRD-V4.0-新产品需求文档.md` SHALL be used as product intent and gap analysis, but completion SHALL be proven by source code, GitNexus graph evidence, tests, and release gates.

#### Scenario: PRD claims are reviewed

- **GIVEN** the PRD marks a capability as complete or partial
- **WHEN** commercial readiness is assessed
- **THEN** the claim SHALL be checked against code evidence, GitNexus graph evidence, and verification evidence.
