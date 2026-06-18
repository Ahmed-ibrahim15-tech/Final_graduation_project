# Implementation Plan: OpenFin Web — Personal Finance Dashboard (UI)

**Branch**: `001-openfin-web-ui` | **Date**: 2026-06-14 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-openfin-web-ui/spec.md`

## Summary

Build the **desktop-and-responsive web UI** for OpenFin — an Egyptian-market personal-finance
dashboard that "reads bank SMS" — as a faithful recreation of the Claude Design handoff at
`web/OpenFin Web.html`, running entirely on **bundled mock data** (no backend, no real auth, no
persistence beyond theme/accent). Scope is nine user stories: the bento **Overview**, a 3-step
**Add-transaction** wizard, **Activity** (search/filter + parsed-SMS detail drawer), **Analytics**,
**Budgets & goals**, **Ask Fin** (scripted chat), **Accounts**, **Settings/personalization**
(light-dark + 4 accents), and net-new mock **login/sign-up**.

Technical approach: **React 19 + Vite + TypeScript + Tailwind CSS v4** (the constitution's fixed
stack). The design's evolved-Material-3 token system is preserved as **runtime CSS custom
properties** (so the live theme + 4-accent recolor works with zero rebuild) and exposed to Tailwind
as semantic utilities. The four bespoke **SVG charts** (donut, area trend, category bars, sparkline)
and the **rAF count-up / IntersectionObserver draw-in** motion helpers are ported verbatim rather
than replaced with libraries. In-session state lives in a single React **Context** store mirroring
the prototype's `OFContext`; only **theme + accent** persist (localStorage). **React Router**
provides the auth gate and the seven section routes. Critical flows (mock auth, add/delete
transaction, edit budget, create goal / add funds) get **failing-first tests** per the constitution.

## Technical Context

**Language/Version**: TypeScript 5.x on React 19 (constitution: React ≥19).

**Primary Dependencies**: Vite (build/dev), Tailwind CSS v4 (token-driven styling), React Router v7
(routing + auth gate). No charting library, no animation library, no state library (see Research —
all rejected under Principle V). Material Symbols Rounded (variable icon font) + Roboto / Roboto Mono.

**Storage**: None in scope. `localStorage` for the two persisted preferences (theme, accent) only.
All domain state (transactions, budgets, goals, toggles, auth/session) is in-memory and resets on
reload (FR-039). MongoDB + the shared API (constitution) are explicitly deferred to a later non-UI
milestone.

**Testing**: Vitest + React Testing Library (+ jsdom) for unit/interaction; Playwright for E2E of
critical flows; `@axe-core/playwright` for an accessibility smoke on key screens.

**Target Platform**: Evergreen browsers (Chrome/Edge/Firefox/Safari). Relies on `color-mix()`,
CSS custom properties, IntersectionObserver, `prefers-reduced-motion` — all broadly supported.
Single-page app, client-rendered.

**Project Type**: Single web frontend project (this repository is the web client only, per the
constitution). No backend/`api/` directory in this feature.

**Performance Goals**: 60 fps entrance/chart animations; instant (<100ms) in-session state updates
after a mutation; first meaningful paint of the Overview fast enough that SC-008 (identify net
worth / spend / savings within 10s) and SC-002 (add a transaction in <30s) hold comfortably.

**Constraints**: Full visual parity with the handoff in **both** light and dark themes and across
**all four** accents (SC-005). No chart/ring/count-up may settle blank (SC-006). Fully responsive
with **no horizontal scroll, clipping, or overlap** at any width; sidebar → bottom nav on mobile
(FR-043, Principle VI). Touch targets ≥44px. Reduced-motion users still get fully-settled final
states.

**Scale/Scope**: 7 sections + 5 overlays (Add-tx wizard, tx-detail drawer, new-goal modal,
edit-budget modal, link-account modal) + 2 net-new auth screens + global search + toasts. ~14
seed transactions, 4 accounts, 5 budgets, 3 goals, 6-month trend, 4 insights, scripted chat.
Roughly 30–40 components across ui / charts / overlays / shell / dashboard.

## Constitution Check

*GATE: evaluated against `.specify/memory/constitution.md` v1.1.0. Re-checked after Phase 1 design — still PASS.*

| Principle | Verdict | Notes |
|-----------|---------|-------|
| **I. Cross-Platform Parity via a Shared Contract** | PASS (deferred) | No backend in this UI-only milestone, so there is no API contract to honor yet. Mitigation: **all** data flows through one typed module (`src/data/mock.ts` typed by `src/types`), shaped to mirror future API resources; client-side aggregations (net worth, budget %, money in/out) are isolated presentation derivations, not business rules embedded in components. When the backend lands, the data module becomes an API client and aggregations move server-side without restructuring screens. No divergence-prone logic is hard-coded. |
| **II. Component-Driven, Accessible UI** | PASS | Small, single-responsibility components (`Card`, `Button`, `Ring`, `Donut`, …) composed into screens. Styling is **token-driven** (M3 vars → Tailwind utilities); runtime `style` is reserved for genuinely dynamic values (SVG geometry, computed `color-mix` on a category color, progress widths). Baseline a11y: semantic `<button>`/`<nav>`/`<header>`/`<main>`, Esc-to-dismiss + focus-trapped overlays, labeled inputs, ⌘K affordance, M3 contrast tokens. a11y smoke tests included. |
| **III. Test-First for Critical Paths (NON-NEGOTIABLE)** | PASS | Critical flows = mock login/sign-up routing (US9), add-transaction validation + submit (US2), delete transaction (irreversible), edit budget, create goal / add funds. Each gets a test that **fails first**, then the implementation. UI polish (charts, count-up, theming visuals, responsive reflow) is exempt from test-first but gets cheap smoke coverage. |
| **IV. Validated, Type-Safe Data Flow** | PASS (scoped) | TypeScript types for every entity, shared end-to-end from the data module through the store to components. No DB/API boundary exists in this milestone, so MongoDB schema validation is N/A here and deferred with the backend. The `src/types` definitions are authored now so they become the seed for the future shared/generated contract. |
| **V. Simplicity First (YAGNI)** | PASS | Rejected: charting libs (bespoke SVG is ~120 lines and accent-token-driven), animation libs (CSS + two small hooks already cover it), state libs (Context suffices). The **one** added dependency, React Router, is justified by a real need — an auth entry gate plus seven bookmarkable section routes and a logout path. No speculative abstraction. |
| **VI. Responsive & Adaptive Layout** | PASS | Tailwind breakpoints + relative units. Desktop: 260px sticky sidebar + ≤1360px content. Tablet: bento collapses to fewer columns; sidebar may rail/hide. Mobile: sidebar → fixed bottom nav (5 primary destinations), grids → single column, modals → near-full-height sheets, ≥44px targets, no horizontal scroll/overlap at any width. |

**Result**: No unjustified violations. **Complexity Tracking is empty** (React Router is justified
above, not a violation).

## Project Structure

### Documentation (this feature)

```text
specs/001-openfin-web-ui/
├── plan.md              # This file (/speckit-plan output)
├── spec.md              # Feature specification
├── research.md          # Phase 0 — technical decisions & rationale
├── data-model.md        # Phase 1 — entities, fields, derived values
├── quickstart.md        # Phase 1 — runnable validation guide
├── contracts/           # Phase 1 — UI-only "contracts"
│   ├── README.md            # what "contract" means for a UI-only build
│   ├── types.contract.ts    # entity + data-module TypeScript shapes (future-API seed)
│   ├── app-store.contract.ts# store state + actions + routing surface
│   └── design-tokens.contract.md  # M3 token set, accent system, type scale
└── checklists/
    └── requirements.md  # Spec quality checklist (already passing)
```

### Source Code (repository root)

```text
index.html
vite.config.ts
tsconfig.json
vitest.config.ts
playwright.config.ts
package.json
postcss.config / tailwind config (Tailwind v4 CSS-first; @theme in styles/index.css)

src/
├── main.tsx                    # ReactDOM root
├── App.tsx                     # Router + ThemeProvider + AppStore providers
├── routes/
│   ├── app-layout.tsx          # protected shell: Sidebar + Topbar + <Outlet/> + Overlays + BottomNav
│   ├── login.tsx               # net-new mock login (entry point)
│   ├── signup.tsx              # net-new mock sign-up
│   ├── overview.tsx            # US1 bento dashboard
│   ├── activity.tsx            # US3
│   ├── analytics.tsx           # US4
│   ├── budgets.tsx             # US5
│   ├── ask-fin.tsx             # US6
│   ├── accounts.tsx            # US7
│   └── settings.tsx            # US8
├── components/
│   ├── ui/                     # Icon, Card, Button, IconButton, Avatar, Segmented, Bar, Ring, Pill, Switch, Field, Select
│   ├── charts/                 # Donut, TrendChart, CatBars, Sparkline
│   ├── overlays/               # Modal, Drawer, Toast, AddTransactionModal, TxDetailDrawer, NewGoalModal, EditBudgetModal, LinkAccountModal
│   ├── shell/                  # Sidebar, Topbar, BottomNav, NavItem, GlobalSearch
│   └── dashboard/              # GridCard, CardTitle, StatHeader, AccountRow, TxRow
├── store/
│   ├── AppStore.tsx            # in-session domain + UI state + actions (Context); mirrors prototype OFContext
│   └── ThemeProvider.tsx       # theme + accent, persisted to localStorage; applies accentVars to root
├── hooks/
│   ├── useCountUp.ts           # rAF count-up, reduced-motion aware (port of anim.jsx)
│   ├── useInView.ts            # IntersectionObserver once-in-view (port of anim.jsx)
│   ├── usePersistedState.ts    # localStorage-backed state for theme/accent
│   └── useOF.ts                # typed AppStore consumer hook
├── lib/
│   ├── format.ts               # formatEGP(n, { sign, dec }) — port of EGP()
│   ├── tokens.ts               # ACCENTS, accentVars(), buildRamp()
│   └── chat.ts                 # matchReply() intent matcher
├── data/
│   └── mock.ts                 # USER, CATS, ACCOUNTS, TX, BUDGETS, GOALS, SPEND_BY_CAT, TREND, INSIGHTS, AI_SUMMARY, CHAT_*
├── types/
│   └── index.ts                # entity types (the data contract)
└── styles/
    ├── tokens.css              # :root + .dark M3 vars, type scale, state layer, keyframes
    └── index.css               # Tailwind v4 entry + @theme mapping to the vars

tests/
├── unit/                       # Vitest + RTL (wizard, store reducers, format, matchReply, search)
└── e2e/                        # Playwright (login→overview, add tx, delete tx, edit budget, add goal, theme/accent, a11y smoke)
```

**Structure Decision**: Single web frontend project (constitution: "this repository contains the
WEB client only"). The handoff's 11 `.jsx` files map cleanly onto the directories above — `web-kit`
→ `components/ui`, `web-charts` → `components/charts`, `web-modals`/`web-ui2` overlays →
`components/overlays`, `web-dashboard` → `components/shell` + `components/dashboard`, `web-screens-*`
→ `routes/*`, `data`/`anim`/`web-app` store logic → `data` + `hooks` + `store`. The prototype's
inline-styled, `window`-global, Babel-in-browser structure is **not** copied; only its visual output
and behavior are recreated (per the README and Assumptions).

## Complexity Tracking

> No constitution violations require justification. Table intentionally empty.

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| — | — | — |
