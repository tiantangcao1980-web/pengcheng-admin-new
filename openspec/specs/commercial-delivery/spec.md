# Commercial Delivery Specification

## Purpose

Define the commercial delivery contract for moving `pengcheng-admin` from its current V3/V4 transitional state into a verified, releasable SMB collaboration product.

This spec is the stable target state. Change proposals under `openspec/changes/` may add, modify, or remove requirements before they are archived into this baseline.

## Requirements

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

### Requirement: Verification Gates Must Cover The Objective

The delivery process SHALL not rely on proxy signals alone.

#### Scenario: Tests pass but a requirement is uncovered

- **GIVEN** a verification command passes
- **WHEN** a requirement is not covered by that command
- **THEN** the requirement SHALL remain incomplete until direct evidence is collected or residual risk is explicitly accepted.

### Requirement: PRD V4.0 Is Planning Input, Not Completion Evidence

`doc/PRD-V4.0-新产品需求文档.md` SHALL be used as product intent and gap analysis, but completion SHALL be proven by source code, GitNexus graph evidence, tests, and release gates.

#### Scenario: PRD claims are reviewed

- **GIVEN** the PRD marks a capability as complete or partial
- **WHEN** commercial readiness is assessed
- **THEN** the claim SHALL be checked against code evidence, GitNexus graph evidence, and verification evidence.
