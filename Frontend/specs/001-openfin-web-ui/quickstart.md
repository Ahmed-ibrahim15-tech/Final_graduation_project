# Quickstart — OpenFin Web UI

A runnable validation guide for the mock-data web build. It proves each user story end-to-end against
[spec.md](./spec.md). For shapes see [data-model.md](./data-model.md) and
[contracts/](./contracts/); for the why behind the stack see [research.md](./research.md).

## Prerequisites

- Node 20+ and a package manager (pnpm/npm).
- Stack (constitutional): React 19, Vite, TypeScript, Tailwind CSS v4. Added: React Router v7.
  Dev/test: Vitest, React Testing Library, Playwright, @axe-core/playwright.

## Setup & run

```bash
pnpm install
pnpm dev            # Vite dev server — open the printed localhost URL
pnpm build          # production build
pnpm preview        # serve the build
```

## Test commands

```bash
pnpm test           # Vitest unit/interaction (jsdom)
pnpm test:watch     # Vitest watch
pnpm e2e            # Playwright E2E (critical flows + a11y smoke)
pnpm lint && pnpm typecheck   # pre-merge gates (constitution: lint, format, types, tests)
```

> **Test-first (Constitution III, NON-NEGOTIABLE)**: for the critical flows below, write the test and
> watch it **fail** before implementing. Critical flows = mock auth (V1), add transaction (V2),
> delete transaction (V3.5), edit budget (V5.2), create goal / add funds (V5.3–V5.4).

---

## Validation scenarios

Each maps to a user story / FRs and to a Success Criterion. "Expect" lines are the pass conditions.

### V1 — Sign in / create account (US9 · FR-040/041 · SC-010)
1. Launch the app fresh → **login screen** is the entry point.
2. Switch to **sign-up**, then back → each form renders.
3. Submit either form (any input) → routed to **/overview**.
4. From **Settings → Log out** → returned to **/login**.
- **Expect**: no credential validation; auth gate redirects unauthenticated visits to `/login`;
  round-trip < 15s.

### V2 — Add a transaction (US2 · FR-010–014 · SC-002)
1. From any screen, click **Add transaction** (topbar) → wizard opens at step 1, fields reset.
2. Leave amount empty → **Continue disabled**. Enter an amount (or a quick-amount chip), press Enter →
   advances. (Expense → category step; choose **Income** → category step **skipped**, fields relabel
   "Amount received / Source / Deposit to".)
3. On details, leave merchant empty → **Add disabled**. Fill merchant, pick account/date/note → the
   **live preview** updates.
4. Click a completed progress segment / **Back** → returns with prior choices intact (recap pills).
5. Confirm → wizard closes, **"Transaction added"** toast, new tx at **top** of Recent/Activity,
   spent total + donut update.
- **Expect**: validation gates hold; income positive & category=income; whole flow < 30s.

### V3 — Activity: search, filter, detail (US3 · FR-015–020 · SC-004)
1. Open **Activity** → money-in / out / net stats; list grouped by date ("Today"/"Yesterday"/full),
   per-day total; count shows "this period".
2. Type a search term → list narrows by merchant/note; count shows **"filtered"**; stats recompute.
3. Apply a **category** and/or **account** filter → list + stats recompute for the filtered set.
4. Set filters that match nothing → **"No transactions found"** empty state.
5. Click a transaction → **detail drawer** shows signed amount (2-dec), merchant, note, category,
   date, time, account, **Cleared** status, and the **parsed bank SMS**.
6. In the drawer, **Delete** → tx removed + **"Transaction deleted"** toast. (Split / Recategorize →
   "demo only" toast.)
- **Expect**: filters compose; stats always match the visible set.

### V4 — Analytics (US4 · FR-021/022 · SC-006)
1. Open **Analytics** → stat cards (total spent + MoM delta, per-day avg, top category, tx count);
   donut with **% legend** + center total; horizontal category bars; spending-vs-income trend;
   top-merchants list — all animate in.
2. Click **Export** → "demo only" toast (no file).
- **Expect**: legend percentages sum sensibly; no chart settles blank (also after scrolling into
  view / with reduced motion).

### V5 — Budgets & goals (US5 · FR-023–027 · SC-007)
1. Open **Budgets** → overall ring (% used) + over/under pill; Fin's plain-language read; per-category
   rows (over rows flagged red + "over by").
2. **Edit** a category limit (chips available), save → row reflects new limit + **"Budget updated"**.
3. **Add funds** to a goal → ring/amount advance + toast. Keep adding until target → action shows
   **"Goal reached"** and is disabled.
4. **New goal** with a name, positive target, icon → appears in the goals list.
- **Expect**: when total spend > total limit the overall ring/pill read **over** in the negative
  color.

### V6 — Ask Fin (US6 · FR-028)
1. Open **Ask Fin** → greeting + 4 suggestion chips.
2. Click a chip and type free-text intents ("where did my money go", "can I afford…", "hit my goal
   faster", "find subscriptions") → after a **typing indicator**, an intent-matched reply (some with
   bullets / inline category chart / highlighted note).
- **Expect**: each intent returns its matching scripted reply; default reply for unmatched input.

### V7 — Accounts (US7 · FR-029/030)
1. Open **Accounts** → total net worth split into assets/liabilities; one card per account
   (gradient header, masked number, type, balance — negatives styled as liabilities, tx count, SMS
   sender).
2. **Link account** → bank/wallet grid; selecting one → **"… linked — reading SMS"** toast, modal
   closes, no real account added.

### V8 — Personalization (US8 · FR-031/032 · SC-003)
1. Toggle **dark mode** from the topbar **and** from Settings → entire UI switches.
2. Select each **accent** (Evergreen/Deep Sea/Iris/Copper) in Settings → charts, ramp, bars,
   sidebar highlights, buttons, Fin avatar all recolor **without reload**.
3. Toggle a notification/privacy preference → reflects new state (in-session).
4. **Reload** → **theme + accent persist**; all other state (tx/budgets/goals/toggles/auth) resets to
   seed.
- **Expect**: 100% consistent recolor; only theme+accent survive reload (FR-039).

### V9 — Navigation & responsive (FR-001–004, 043 · SC-001/009)
1. Each of the 7 sections reachable from the sidebar in **one click**; active item marked; content
   scrolls beneath the sticky topbar.
2. Resize to tablet → bento collapses to fewer columns; to mobile → **sidebar replaced by a fixed
   bottom nav** (5 primary destinations), grids single-column, modals become sheets.
- **Expect**: **no horizontal scroll, clipping, or overlap** at any width; touch targets ≥44px.

### V10 — Global search (FR-042 · SC-011)
1. Use the topbar search (⌘K affordance) → typing a merchant/category/account term surfaces matching
   **transactions and accounts**.
2. Select a transaction → its **detail drawer** opens; select an account → navigates to **Accounts**.
- **Expect**: notifications control remains presentational (no feed).

---

## Done-when (acceptance)

- All V1–V10 pass in **both** light and dark and across **all four** accents (SC-005).
- All monetary values render as `E£`-prefixed EGP, signed/2-dec where specified (FR-034/SC-006).
- Critical-flow tests (V1, V2, V3.5, V5.2, V5.3–V5.4) were written failing-first and now pass
  (Constitution III); lint, typecheck, and the suites are green (pre-merge gates).
