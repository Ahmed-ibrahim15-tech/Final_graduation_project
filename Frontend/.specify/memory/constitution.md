<!--
SYNC IMPACT REPORT
==================
Version change: 1.0.0 → 1.1.0
Bump rationale: MINOR — added a new principle (VI. Responsive & Adaptive Layout).
No existing principle was redefined or removed; existing guidance is unchanged.

Principles (6):
  I.   Cross-Platform Parity via a Shared Contract
  II.  Component-Driven, Accessible UI
  III. Test-First for Critical Paths (NON-NEGOTIABLE)
  IV.  Validated, Type-Safe Data Flow
  V.   Simplicity First (YAGNI)
  VI.  Responsive & Adaptive Layout            (added in 1.1.0)

Sections:
  - Technology & Architecture Constraints
  - Development Workflow & Quality Gates
  - Governance

Removed sections: none.

Templates / artifacts reviewed for consistency:
  ✅ .specify/templates/plan-template.md      — "Constitution Check" gate is generic; no edit needed.
  ✅ .specify/templates/spec-template.md       — requirement language aligns; no principle-specific edit needed.
  ✅ .specify/templates/tasks-template.md      — test-first ordering aligns with Principle III; no edit needed.
  ✅ .specify/templates/checklist-template.md   — generic; no edit needed.
  ✅ CLAUDE.md                                  — points agents to current plan; consistent with Governance.

Deferred TODOs: none.
  - PROJECT_NAME uses the working title "GraduationProject" (derived from the repository
    directory). Rename via a PATCH amendment once an official product name is chosen.
-->

# GraduationProject Constitution

## Core Principles

### I. Cross-Platform Parity via a Shared Contract

The web client (this repository) and the mobile client (separate repository) MUST be backed
by the same backend API and the same data model. Business logic and data rules live behind
the API, never duplicated in or diverged across clients. The API contract — endpoints,
request/response schemas, and error shapes — is the single source of truth, and it MUST be
versioned and documented before either client consumes a change.

**Rationale**: The project ships web and mobile experiences that must stay in sync. A shared,
versioned contract is the only reliable mechanism that prevents the two clients from drifting
apart in behavior or data.

### II. Component-Driven, Accessible UI

UI MUST be composed from small, reusable, single-responsibility React components. Styling
MUST use Tailwind CSS driven by a shared design-token configuration; ad-hoc one-off styles
that bypass the token system are NOT permitted. Every interactive surface MUST meet a baseline
of accessibility: semantic HTML, keyboard operability, labeled controls, and sufficient color
contrast.

**Rationale**: Reusable, token-driven components reduce defects, keep the web experience
visually consistent, and make it feasible to mirror the same design language on mobile.

### III. Test-First for Critical Paths (NON-NEGOTIABLE)

Critical user-facing flows — authentication, data creation/modification, and any irreversible
action — MUST have automated tests written before or alongside the implementation, and those
tests MUST fail before the code that satisfies them exists. Non-critical UI polish is exempt,
but no critical flow ships without a passing test that demonstrably failed first.

**Rationale**: Tests written after the fact tend to encode bugs rather than catch them. Forcing
a red test first on the flows that matter most guarantees they are actually verified.

### IV. Validated, Type-Safe Data Flow

MongoDB's flexible schema MUST be constrained by explicit schema validation at the API boundary;
no unvalidated client input may reach the database. Types MUST be shared or generated from the
contract so the same shapes are enforced end to end. Data integrity is the responsibility of the
API layer, not the database engine.

**Rationale**: A schemaless database without boundary discipline silently corrupts data and lets
the two clients diverge. Validation plus shared types keep stored data trustworthy and consistent
across web and mobile.

### V. Simplicity First (YAGNI)

Implement the minimum that satisfies the current specification. No speculative abstraction, no
unrequested configurability, no infrastructure built for hypothetical future needs. Prefer the
well-supported defaults of the chosen stack over custom machinery. Any complexity that violates
this principle MUST be justified in the plan's Complexity Tracking table or it does not ship.

**Rationale**: A graduation project has a fixed timeline and must remain reviewable and
maintainable. Simpler code ships sooner, breaks less, and is easier to evaluate.

### VI. Responsive & Adaptive Layout

The web UI MUST be fully responsive. Every page and component MUST render and remain usable
from small mobile-width viewports up through large desktop displays, with no horizontal
scrolling, clipped content, or overlapping elements at any supported width. Layouts MUST adapt
fluidly using Tailwind's responsive breakpoints and relative units rather than fixed pixel
dimensions, and touch targets MUST stay adequately sized on small screens.

**Rationale**: Users reach the web app from a wide range of screen sizes, and the project also
ships a mobile client. A responsive, adaptive layout guarantees a usable experience on every
device and reinforces the cross-platform parity established in Principle I.

## Technology & Architecture Constraints

- **Web frontend**: React (version 19 or newer) built and served with Vite; Tailwind CSS for
  all styling.
- **Language**: TypeScript SHOULD be used across the codebase to satisfy Principle IV's
  type-safety requirement.
- **Database**: MongoDB, accessed exclusively through the backend API. Clients MUST NOT connect
  to the database directly.
- **Repository scope**: This repository contains the WEB client only. The mobile client lives in
  a separate repository and MUST remain feature- and contract-compatible with the web client.
- **Configuration & secrets**: All configuration MUST be supplied via environment variables.
  Secrets MUST NOT be committed to the repository.

## Development Workflow & Quality Gates

- **Spec-Driven flow**: Work proceeds through the Spec Kit pipeline — constitution →
  `/speckit-specify` → `/speckit-plan` → `/speckit-tasks` → `/speckit-implement`.
- **Pre-merge gates**: Every change MUST pass linting, formatting, type-checking, and the test
  suite before it is merged.
- **Review**: Changes MUST be reviewed (peer or advisor sign-off where applicable) before merging
  to the main branch.
- **Contract synchronization**: Any API or data-model change that affects the mobile client MUST
  be versioned and communicated so the mobile repository can stay in sync (Principle I).

## Governance

This constitution supersedes ad-hoc practices. When guidance conflicts, the constitution wins.

- **Amendments** require a documented proposal, a version bump per the policy below, and updates
  to any dependent templates affected by the change.
- **Versioning policy** (semantic): MAJOR for backward-incompatible governance or principle
  removals/redefinitions; MINOR for a newly added principle or materially expanded guidance;
  PATCH for clarifications and non-semantic refinements.
- **Compliance**: Every implementation plan MUST include a Constitution Check. Violations MUST be
  justified in the plan's Complexity Tracking table; unjustified violations block the plan.
- **Runtime guidance** for coding agents lives in `CLAUDE.md` and the active plan; those files
  defer to this constitution on any matter of principle.

**Version**: 1.1.0 | **Ratified**: 2026-06-14 | **Last Amended**: 2026-06-14
