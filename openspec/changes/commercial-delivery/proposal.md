# Commercial Delivery Proposal

## Why

The project already contains substantial product code, but the current state is split across a stable-but-stale `main`, an active PR #6, and a noisy local worktree with generated static assets. Development must pause long enough to make the knowledge graph, specification, and quality gates trustworthy.

The business goal is to move from "large codebase with many implemented modules" to "commercially deliverable product with complete user loops, reliable tests, and deployment readiness."

## What Changes

This change establishes the commercial delivery operating spec:

- GitNexus index calibration becomes a required pre-development gate.
- PRD V4.0 is converted into executable OpenSpec requirements.
- Current implementation is classified by complete loop, partial loop, and missing commercial capability.
- PR #6 is treated as a high-impact candidate branch, not as a completed delivery branch, until its tests pass and conflicts are resolved.
- The first development lane fixes validation blockers before adding more feature surface.

## Product Loops

MVP commercial delivery is organized by five closed loops:

1. Account and organization: company registration, bootstrap, invite, role, permission, login.
2. OA: attendance, leave/compensate, todo, meeting, notification, IM.
3. CRM: lead/customer, assignment, follow-up, deal, public-pool recovery, import/export.
4. AI assistant: chat, memory, knowledge, MCP tools, copilot entry, smart reminders.
5. Mobile office: UniApp/native app coverage for OA, CRM, AI assistant, and approval.

## Non-Goals For First Lane

- Do not add unrelated new modules before fixing PR #6 blockers.
- Do not expand payment/WeChat/Alipay feature surface beyond feature-flagged hardening.
- Do not rely on generated static bundle files for architecture or route analysis.
- Do not claim commercial readiness using documentation-only evidence.

## Success Criteria

- GitNexus main and active delivery branch indexes are fresh and noise-filtered.
- OpenSpec files exist and map PRD requirements to code evidence and gates.
- `scripts/verify-local.sh` passes on the active delivery branch.
- PR #6 or its successor branch is conflict-resolved and has clear residual risk notes.
- MVP requirements are tracked as complete, partial, or planned with code evidence.
