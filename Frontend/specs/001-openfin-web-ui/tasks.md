---
description: "Task list for OpenFin Web UI implementation"
---

# Tasks: OpenFin Web — Personal Finance Dashboard (UI)

**Input**: Design documents from `/specs/001-openfin-web-ui/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md (all present)

**Tests**: Per the constitution (Principle III, NON-NEGOTIABLE), test tasks are included **only for
the critical flows** — mock auth (US9), add transaction (US2), delete transaction (US3), edit budget
& goals (US5), and theme/accent persistence (US8). These are written **test-first (must FAIL before
implementation)**. Read-only/polish screens (US1, US4, US6, US7) get cheap smoke coverage in Polish.

**Organization**: Tasks are grouped by user story. Priority order: P1 (US1, US2) → P2 (US3, US4,
US5, US9) → P3 (US6, US7, US8). US1 is the MVP.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete tasks)
- **[Story]**: US1–US9 for user-story phases; Setup/Foundational/Polish have no story label
- All paths are repo-relative (single web frontend project, per plan.md Structure Decision)

> ⚠️ **Shared file**: `src/components/overlays/Overlays.tsx` is edited by T024, T036, T045, T052,
> T057 — those registrations are **sequential** (never mark them [P] together).

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Initialize the Vite + React 19 + TypeScript + Tailwind v4 project and tooling.

- [X] T001 Scaffold a Vite React-TS app at the repo root (`index.html`, `src/main.tsx`, `src/App.tsx`, `package.json`, `tsconfig.json`, `vite.config.ts`)
- [X] T002 [P] Install runtime deps (`react@^19`, `react-dom@^19`, `react-router-dom@^7`) in `package.json`
- [X] T003 [P] Install & configure Tailwind CSS v4 (`@tailwindcss/vite` plugin in `vite.config.ts`) and create the Tailwind entry `src/styles/index.css`
- [X] T004 [P] Configure ESLint + Prettier (`eslint.config.js`, `.prettierrc`) for React/TS
- [X] T005 [P] Configure Vitest + React Testing Library + jsdom (merged into `vite.config.ts`, `tests/setup.ts`)
- [X] T006 [P] Configure Playwright (`playwright.config.ts`, `tests/e2e/` dir, dev-server webServer)
- [X] T007 [P] Add fonts & base body styles in `index.html`: Roboto, Roboto Mono, Material Symbols Rounded (variable axes)
- [X] T008 Add npm scripts (`dev`, `build`, `preview`, `test`, `test:watch`, `e2e`, `lint`, `typecheck`) in `package.json`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Shared types, data, tokens, store, primitives, and the app shell that **every** user
story renders against.

**⚠️ CRITICAL**: No user-story phase can begin until this phase is complete.

- [X] T009 [P] Create entity types in `src/types/index.ts` (port `contracts/types.contract.ts`: User, Category, Account, Transaction, Budget, SavingsGoal, Insight, TrendPoint, SpendByCat, Chat*, AccentKey, ThemeMode)
- [X] T010 [P] Create the mock data module `src/data/mock.ts` (USER, CATS, ACCOUNTS, TX, BUDGETS, GOALS, SPEND_BY_CAT, TREND, INSIGHTS, AI_SUMMARY, CHAT_SEED/SUGGESTIONS/REPLIES) typed by T009 — values from data-model.md
- [X] T011 [P] Create design tokens `src/styles/tokens.css` (`:root` light + `.dark` dark M3 variables, `.t-*` type scale, `.num`/`.mono`, `.state` layer, `.scroll`, keyframes `fadeUp`/`fadeIn`/`modalPop`/`drawerIn`/`toastIn`/`shimmer`/`blink`/`float-soft`) — per design-tokens.contract.md
- [X] T012 Map tokens to Tailwind utilities via `@theme inline` in `src/styles/index.css` (import `tokens.css`; expose `--color-surface`, `--color-on-surface`, `--color-primary`, … backed by the CSS vars) — depends on T011
- [X] T013 [P] Create `src/lib/tokens.ts` (`ACCENTS`, `accentVars(accent, dark)`, `buildRamp(dark)`)
- [X] T014 [P] Create `src/lib/format.ts` (`formatEGP(n, { sign, dec })` with `E£` prefix and `−` glyph)
- [X] T015 [P] Create animation hooks `src/hooks/useCountUp.ts` and `src/hooks/useInView.ts` (rAF + IntersectionObserver, `prefers-reduced-motion` aware, guaranteed-settle)
- [X] T016 [P] Create `src/hooks/usePersistedState.ts` (localStorage-backed, safe parse + default)
- [X] T017 Create `src/store/ThemeProvider.tsx` (theme + accent via T016, applies `accentVars` inline on root + toggles `.dark`) — depends on T013, T016
- [X] T018 Create `src/store/AppStore.tsx` + `src/hooks/useOF.ts` (in-session `tx`/`budgets`/`goals`/`accounts`/`authed`; UI state `openTx`/`addOpen`/`newGoalOpen`/`editBudgetCat`/`linkOpen`/`toast`; actions `addTx`/`deleteTx`/`addGoal`/`addGoalFunds`/`setBudgetLimit`/`toast`/`login`/`logout`; `ramp` from `buildRamp`) — depends on T009, T010, T013
- [X] T019 [P] Create UI primitives `src/components/ui/`: `Icon`, `Card`, `Button`, `IconButton`, `Avatar`
- [X] T020 [P] Create UI primitives `src/components/ui/`: `Segmented`, `Bar`, `Ring`, `Pill`
- [X] T021 [P] Create form primitives `src/components/ui/`: `Switch`, `Field`, `Select`
- [X] T022 [P] Create chart components `src/components/charts/`: `Donut`, `TrendChart`, `CatBars`, `Sparkline` — depends on T015, T019, T020 (consume `ramp`)
- [X] T023 [P] Create overlay shells `src/components/overlays/`: `Modal`, `Drawer`, `Toast` (Esc-dismiss, backdrop-dismiss, spring animations) — depends on T019
- [X] T024 Create `src/components/overlays/Overlays.tsx` container (mount point — initially empty) and mount the `Toast` host wired to the store — depends on T023, T018
- [X] T025 [P] Create page shell `src/components/dashboard/Screen.tsx` (`Screen` wrapper + `PageHead`) shared by all section screens
- [X] T026 Create shell `src/components/shell/`: `Sidebar` (NAV_MAIN/NAV_SECONDARY, brand, OpenFin Plus nudge, user card), `Topbar` (search field, date, theme toggle, notifications badge, Add button), `BottomNav` (mobile, 5 primary destinations), `NavItem` — depends on T019, T020
- [X] T027 Create protected layout route `src/routes/app-layout.tsx` (`Sidebar` + sticky `Topbar` + scrollable `<Outlet/>` + `Overlays` + responsive `BottomNav`) — depends on T026, T024
- [X] T028 Wire the router + providers in `src/App.tsx` (`createBrowserRouter`: public `/login`,`/signup` stubs + protected `app-layout` with child routes `overview`/`activity`/`analytics`/`budgets`/`ask-fin`/`accounts`/`settings` as stubs; wrap in `ThemeProvider` + `AppStore`; `authed` defaults `false` for US9) and render in `src/main.tsx` — depends on T027, T017, T018

**Checkpoint**: Foundation ready — the shell renders, theme/accent switch live, stub routes resolve. User stories can now begin.

---

## Phase 3: User Story 1 - See my whole financial picture at a glance (Priority: P1) 🎯 MVP

**Goal**: The bento **Overview** dashboard — net worth, spent-vs-budget, savings, trend, donut,
accounts, recent tx, Fin panel, category budgets, savings goals — with count-up + draw-in motion.

**Independent Test**: Load the app at `/overview`; confirm all cards render with correctly formatted
EGP, the greeting + AI summary, an animated net-worth hero, over-budget rows flagged red, and that
"See all / Analytics / Manage budgets / All accounts" links navigate to the right section.

### Implementation for User Story 1

- [X] T029 [P] [US1] Create dashboard sub-components `src/components/dashboard/`: `GridCard`, `CardTitle`, `StatHeader` — depends on T019, T020
- [X] T030 [P] [US1] Create dashboard rows `src/components/dashboard/`: `AccountRow`, `TxRow` (shared with US3/US7, owned here as earliest consumer) — depends on T019, T014
- [X] T031 [US1] Implement the Overview screen `src/routes/overview.tsx`: greeting + AI summary + period `Segmented`; 12-col bento → net-worth hero (`CountUp` + `Sparkline` + change pill), spent-this-month (`CountUp` + `Bar` + `Pill` + days-left), projected savings (`Ring` + `CountUp`), spending trend (`TrendChart` + delta + legend), by-category `Donut` + top cats, Accounts (`AccountRow`), Recent tx (`TxRow`, click → `setOpenTx`), Fin panel (insight + 2 suggestion chips + ask entry), category budget bars (over flagged), savings-goal rings — depends on T029, T030, T022, T018
- [X] T032 [US1] Wire Overview card action links in `src/routes/overview.tsx` to navigate (Analytics/Activity/Accounts/Budgets/Ask Fin) and open New goal (`setNewGoalOpen`) — depends on T031

**Checkpoint**: Overview is fully functional and is the demoable MVP. (The recent-tx → detail drawer and "New goal" overlay light up once US3/US5 land; the navigation links work now.)

---

## Phase 4: User Story 2 - Add a transaction quickly (Priority: P1)

**Goal**: A 3-step Add-transaction wizard reachable from every screen; on confirm the tx appears
newest-first and dependent figures update.

**Independent Test**: Open the wizard from the topbar, complete an expense and an income; confirm the
new entry tops Recent/Activity and a success toast shows.

### Tests for User Story 2 (test-first — write, run, and watch FAIL before T035) ⚠️

- [X] T033 [P] [US2] Validation test (FAIL FIRST) in `tests/unit/add-transaction.test.tsx`: Continue disabled until amount > 0; final Add disabled until merchant present; **income skips the category step** and relabels fields
- [X] T034 [P] [US2] Submit/recap test (FAIL FIRST) in `tests/unit/add-transaction-submit.test.tsx`: confirm prepends newest-first, fires "Transaction added" toast, updates spent total + donut; Back / completed-segment click restores prior choices as recap pills

### Implementation for User Story 2

- [X] T035 [US2] Implement `src/components/overlays/AddTransactionModal.tsx` (3 steps: type toggle + amount hero with quick chips + Enter-advance → category grid → merchant `Field` + account chips + date/note `Field`s + live preview; progress bar; recap pills; reset on open; income skips category) — depends on T023, T021, T018
- [X] T036 [US2] Register `AddTransactionModal` in `src/components/overlays/Overlays.tsx` and wire the `Topbar` "Add transaction" + Activity "Add" to `setAddOpen` — depends on T035, T024 (edits shared Overlays.tsx — sequential)

**Checkpoint**: T033/T034 pass; a transaction can be added end-to-end and is reflected across the app.

---

## Phase 5: User Story 9 - Sign in or create an account (mock) (Priority: P2)

**Goal**: Net-new mock login/sign-up as the entry point; submitting routes into Overview; logout
returns to login.

**Independent Test**: Fresh load shows `/login`; switch to sign-up and back; submit → `/overview`;
log out from Settings → `/login`.

### Tests for User Story 9 (test-first — write, run, and watch FAIL before T039) ⚠️

- [X] T037 [P] [US9] Auth routing test (FAIL FIRST) in `tests/e2e/auth.spec.ts`: fresh load shows `/login`; toggle login↔signup; submit → `/overview`; unauthenticated deep-link redirects to `/login`; Settings "Log out" → `/login`

### Implementation for User Story 9

- [X] T038 [US9] Implement the login screen `src/routes/login.tsx` (brand, email/password `Field`s, submit → `login()` → `/overview`, link to sign-up) — net-new UI
- [X] T039 [US9] Implement the sign-up screen `src/routes/signup.tsx` (name/email/password, submit → `login()` → `/overview`, link to login) — net-new UI
- [X] T040 [US9] Wire the auth gate: set `AppStore.authed` default to `false`; make `app-layout` redirect to `/login` when unauthed; `login()` sets authed + navigates; `logout()` clears + navigates; Settings "Log out" calls `logout()` — depends on T038, T039, T027, T018

**Checkpoint**: T037 passes; the app is gated behind mock auth with a working logout.

---

## Phase 6: User Story 3 - Review and search my transaction history (Priority: P2)

**Goal**: Activity list (grouped by date, money-in/out/net, search + category/account filters, empty
state) and the parsed-SMS **detail drawer** with Delete.

**Independent Test**: Open Activity, search + filter (list narrows, stats + count recompute), open a
tx (drawer shows details + parsed SMS), force an impossible filter (empty state), delete a tx.

### Tests for User Story 3 (test-first — write, run, and watch FAIL before T044/T045) ⚠️

- [X] T041 [P] [US3] Delete test (FAIL FIRST) in `tests/unit/tx-delete.test.tsx`: deleting from the drawer removes the row and fires a "Transaction deleted" toast
- [X] T042 [P] [US3] Search/filter test (FAIL FIRST) in `tests/unit/activity-filter.test.tsx`: search narrows by merchant/note + count shows "filtered"; category/account filters recompute money in/out/net; no-match shows the empty state

### Implementation for User Story 3

- [X] T043 [US3] Implement the Activity screen `src/routes/activity.tsx` (PageHead count + "filtered"; money in/out/net `Stat` cards; toolbar `Field` search + 2 `Select`s; list grouped by date with a `REL_DATE` helper + per-day total; "No transactions found" empty state; `TxRow` click → `setOpenTx`; "Add" → `setAddOpen`) — depends on T030, T021, T025, T018
- [X] T044 [US3] Implement `src/components/overlays/TxDetailDrawer.tsx` (signed 2-dec amount, merchant, note, category `Pill`, date/time/account/Cleared, parsed-SMS block, Split/Recategorize demo toasts, Delete → `deleteTx`) — depends on T023, T018
- [X] T045 [US3] Register `TxDetailDrawer` in `src/components/overlays/Overlays.tsx`; confirm Overview recent-tx, Activity rows, and (later) global search all open it — depends on T044, T024 (edits shared Overlays.tsx — sequential)

**Checkpoint**: T041/T042 pass; Activity + detail drawer + delete work independently.

---

## Phase 7: User Story 4 - Understand where my money goes (Priority: P2)

**Goal**: Analytics — headline stats, donut + % legend, category bars, spending-vs-income trend,
top merchants, period control + Export (demo).

**Independent Test**: Open Analytics; confirm all stat cards, donut + legend percentages, bars,
trend, and top merchants render with mock data and animate in.

### Implementation for User Story 4

- [X] T046 [US4] Implement the Analytics screen `src/routes/analytics.tsx` (4 stat cards: total spent + MoM delta, per-day avg, top category, tx count; `Donut` + % legend + center total; `CatBars`; `TrendChart` spending-vs-income; top-merchants list; period `Segmented`; "Export" → demo toast) — depends on T022, T025, T018

**Checkpoint**: Analytics renders independently from the same mock data.

---

## Phase 8: User Story 5 - Manage budgets and savings goals (Priority: P2)

**Goal**: Overall budget ring + Fin's read; editable per-category budgets; goals with add-funds and
create-goal.

**Independent Test**: Edit a category limit (updates + toast), add funds to a goal (advances; reached
disables), create a new goal (appears).

### Tests for User Story 5 (test-first — write, run, and watch FAIL before T050/T051) ⚠️

- [X] T047 [P] [US5] Edit-budget test (FAIL FIRST) in `tests/unit/edit-budget.test.tsx`: saving a new limit (> 0) updates the row and fires "Budget updated"; save blocked when limit ≤ 0
- [X] T048 [P] [US5] Goals test (FAIL FIRST) in `tests/unit/goals.test.tsx`: add funds advances + clamps to target, "Goal reached" disables further adds; create goal requires name + positive target, then appears in the list

### Implementation for User Story 5

- [X] T049 [US5] Implement the Budgets screen `src/routes/budgets.tsx` (overall `Ring` + over/under `Pill`; "Fin's read" list; per-category rows with edit `IconButton` → `setEditBudgetCat`; goal cards with `Ring` + add-funds `Button` + reached state; "New goal" → `setNewGoalOpen`) — depends on T020, T025, T018
- [X] T050 [US5] Implement `src/components/overlays/EditBudgetModal.tsx` (limit `Field` + quick chips, validation, save → `setBudgetLimit`) — depends on T023, T018
- [X] T051 [US5] Implement `src/components/overlays/NewGoalModal.tsx` (name `Field`, target `Field`, `GOAL_ICONS` grid, validation, save → `addGoal`) — depends on T023, T018
- [X] T052 [US5] Register `EditBudgetModal` + `NewGoalModal` in `src/components/overlays/Overlays.tsx`; wire Overview "New goal" + Budgets actions — depends on T050, T051, T024 (edits shared Overlays.tsx — sequential)

**Checkpoint**: T047/T048 pass; budgets + goals are fully interactive.

---

## Phase 9: User Story 6 - Ask the Fin AI assistant (Priority: P3)

**Goal**: A scripted chat with greeting, suggestion chips, typing indicator, and intent-matched
replies (bullets / inline chart / note).

**Independent Test**: Open Ask Fin; send each suggestion chip + a few free-text questions; confirm a
relevant scripted reply after a typing indicator.

### Implementation for User Story 6

- [X] T053 [P] [US6] Create `src/lib/chat.ts` (`matchReply()` keyword intent matcher + reply types) — depends on T009, T010
- [X] T054 [US6] Implement the Ask Fin screen `src/routes/ask-fin.tsx` (greeting header; suggestion chips when seed-only; user/ai message bubbles; blink typing indicator; send via Enter/button; `matchReply` reply with optional `CatBars` chart / bullets / note; ~650ms delay; autoscroll) — depends on T053, T022, T018

**Checkpoint**: Ask Fin returns scripted, intent-matched replies independently.

---

## Phase 10: User Story 7 - Manage connected accounts (Priority: P3)

**Goal**: Net-worth summary (assets/liabilities) + per-account cards + a Link-account flow (toast
only).

**Independent Test**: Open Accounts; confirm summary, one card per mock account with correct
balances/colors, and a Link flow that opens the bank grid and toasts on selection.

### Implementation for User Story 7

- [X] T055 [US7] Implement the Accounts screen `src/routes/accounts.tsx` (net-worth summary with assets/liabilities; account cards — gradient header, masked number, type, balance with negatives as liabilities, tx count, SMS-sender `Pill`; dashed "Link another account" card; "Link account" → `setLinkOpen`) — depends on T019, T020, T025, T018
- [X] T056 [US7] Implement `src/components/overlays/LinkAccountModal.tsx` (`LINKABLE` bank grid; select → toast + close, no account added) — depends on T023, T018
- [X] T057 [US7] Register `LinkAccountModal` in `src/components/overlays/Overlays.tsx`; wire Accounts "Link" buttons — depends on T056, T024 (edits shared Overlays.tsx — sequential)

**Checkpoint**: Accounts + link flow work independently.

---

## Phase 11: User Story 8 - Personalize appearance and review settings (Priority: P3)

**Goal**: Settings screen + light/dark + 4 accents cascading across the whole UI, with theme/accent
persistence.

**Independent Test**: Toggle dark from topbar and Settings; select each accent (whole UI recolors,
no reload); reload preserves theme + accent and resets everything else.

### Tests for User Story 8 ⚠️

- [X] T058 [P] [US8] Persistence test in `tests/e2e/personalization.spec.ts`: toggle dark from topbar + Settings; select each accent (recolor, no reload); **reload persists theme + accent** and resets other state (tx/budgets/goals/toggles/auth) to seed

### Implementation for User Story 8

- [X] T059 [US8] Implement the Settings screen `src/routes/settings.tsx` (Profile card + "Edit" demo; Notifications `Switch`es; Appearance dark `Switch` + 4 accent buttons; Preferences/privacy `Switch`es + currency `Pill` + "Export" demo; "Log out" → `logout`) — depends on T021, T017, T018, T025
- [X] T060 [US8] Verify the topbar theme toggle + accent selection cascade live across charts, ramp, bars, sidebar highlights, buttons, and the Fin avatar (ThemeProvider applies `accentVars` on root) — depends on T059, T017

**Checkpoint**: T058 passes; personalization is consistent and persists correctly.

---

## Phase 12: Polish & Cross-Cutting Concerns

**Purpose**: Features and quality gates that span multiple stories.

- [X] T061 Implement global search `src/components/shell/GlobalSearch.tsx` (⌘K affordance; filter transactions by merchant/note + accounts by bank/label; select tx → open `TxDetailDrawer`, account → navigate to `/accounts`) and wire it into the `Topbar` — depends on T044, T026, T018 (FR-042/SC-011; spans US3 + US7)
- [X] T062 [P] Search test in `tests/unit/global-search.test.tsx`: a merchant/account term surfaces matching tx + accounts; selecting routes/open correctly; notifications stays presentational
- [X] T063 [P] Responsive pass across all screens: sidebar → bottom nav (mobile), bento collapses (tablet), modals/drawer → sheets; verify **no horizontal scroll / clipping / overlap** at mobile/tablet/desktop; touch targets ≥44px (FR-043, Principle VI)
- [X] T064 [P] Accessibility pass + a11y smoke in `tests/e2e/a11y.spec.ts` (axe on Overview, Activity, and an open Modal; verify Esc-dismiss, focus management, labeled controls, ⌘K) (Principle II)
- [X] T065 [P] Reduced-motion verification: with `prefers-reduced-motion`, count-up/rings/charts settle to full state — no blank chart/ring/number (SC-006, edge case)
- [X] T066 [P] Render smoke tests for read-only screens in `tests/unit/screens-smoke.test.tsx` (Overview, Analytics, Accounts, Ask Fin render with correctly formatted EGP and no blank visuals)
- [X] T067 Run the full `quickstart.md` validation (V1–V10) in **both** themes × **all four** accents (SC-005)
- [X] T068 Pre-merge gates: `lint` + format + `typecheck` + `test` (Vitest) + `e2e` (Playwright) all green (constitution Workflow)
- [X] T069 [P] Cleanup: confirm token-driven styling (no stray ad-hoc styles bypassing tokens), remove dead prototype-isms, update repo README with run/test instructions

---

## Dependencies & Execution Order

### Phase dependencies

- **Setup (P1)** → no deps; start immediately.
- **Foundational (P2)** → depends on Setup; **BLOCKS all user stories**.
- **User stories (P3–P11)** → all depend on Foundational. After that:
  - US1 (MVP) first. US2 depends only on Foundational (uses store `addTx`).
  - US9 (auth gate) flips `authed` default to `false` — schedule it once US1/US2 are demoable so earlier manual testing isn't gated; tests still pass in any order.
  - US3/US4/US5 are mutually independent (all read/derive from the same store).
  - US6/US7/US8 independent.
- **Polish (P12)** → after the stories it touches (T061 needs US3's drawer + US7's Accounts).

### Cross-story shared files (sequential, never [P] together)

- `src/components/overlays/Overlays.tsx`: T024 → T036 → T045 → T052 → T057
- `src/components/shell/Topbar.tsx`: T026 (create) → T036 (Add wiring) → T061 (search wiring)
- `src/store/AppStore.tsx`: T018 (create) → T040 (auth default flip)

### Within each story

- Test tasks (US2, US3, US5, US9, US8) are written and **FAIL** before their implementation tasks.
- Primitives/sub-components before screens; screens before overlay registration.

---

## Parallel Opportunities

- **Setup**: T002–T007 in parallel.
- **Foundational**: T009, T010, T011, T013, T014, T015, T016 in parallel; then the primitive groups
  T019, T020, T021 in parallel; T022/T023/T025 in parallel. (T012, T017, T018, T024, T026, T027, T028
  have the deps noted above.)
- **US1**: T029 ∥ T030, then T031 → T032.
- **Critical-flow tests** within a story run in parallel (e.g. T033 ∥ T034; T041 ∥ T042; T047 ∥ T048).
- **Across stories**: once Foundational is done, US3 / US4 / US5 (and US6 / US7 / US8) can be built by
  different developers in parallel — only the shared-file edits above must serialize.

### Parallel Example: Foundational data + tokens layer

```bash
Task: "Create entity types in src/types/index.ts"            # T009
Task: "Create mock data module in src/data/mock.ts"          # T010
Task: "Create design tokens in src/styles/tokens.css"        # T011
Task: "Create src/lib/tokens.ts (ACCENTS/accentVars/buildRamp)"  # T013
Task: "Create src/lib/format.ts (formatEGP)"                 # T014
Task: "Create animation hooks useCountUp/useInView"          # T015
```

### Parallel Example: User Story 5 tests (test-first)

```bash
Task: "Edit-budget test (FAIL FIRST) in tests/unit/edit-budget.test.tsx"   # T047
Task: "Goals test (FAIL FIRST) in tests/unit/goals.test.tsx"               # T048
```

---

## Implementation Strategy

### MVP first (User Story 1)

1. Phase 1 Setup → 2. Phase 2 Foundational (CRITICAL) → 3. Phase 3 US1 Overview → **STOP & VALIDATE**
the Overview independently (formatted EGP, animated hero, over-budget flagging, working nav links) →
demo.

### Incremental delivery

Foundation → **US1 (MVP)** → US2 (add tx) → US9 (auth gate) → US3 (activity/detail) → US4 (analytics)
→ US5 (budgets/goals) → US6 (Ask Fin) → US7 (accounts) → US8 (personalization) → Polish. Each story is
demoable on its own; theme/accent already work from Foundational.

### Parallel team strategy

After Foundational: Dev A → US1+US2; Dev B → US3+US4; Dev C → US5+US9; then split US6/US7/US8.
Serialize only the shared-file edits listed under Dependencies.

---

## Notes

- `[P]` = different files, no incomplete deps. `[Story]` = traceability to spec user stories.
- **Test-first is non-negotiable** for the critical-flow tests (US2, US3, US5, US9, US8): author them,
  run, confirm RED, then implement to GREEN (constitution Principle III).
- Honor token-driven Tailwind styling; reserve inline `style` for dynamic SVG/`color-mix`/widths only.
- Commit after each task or logical group; stop at any checkpoint to validate a story independently.
- Verify parity in **both** themes and **all four** accents before closing a screen (SC-005).
