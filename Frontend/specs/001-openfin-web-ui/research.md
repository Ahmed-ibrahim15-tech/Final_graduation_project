# Phase 0 — Research: OpenFin Web UI

All decisions below are grounded in (a) the constitution v1.1.0 (which **fixes** the stack:
React ≥19, Vite, Tailwind CSS, TypeScript, web-client-only, Simplicity-First), and (b) a full read
of the handoff bundle's web sources (`data.jsx`, `anim.jsx`, `web-kit.jsx`, `web-charts.jsx`,
`web-ui2.jsx`, `web-dashboard.jsx`, `web-app.jsx`, `web-modals.jsx`, `web-screens-1/2.jsx`, and the
HTML token block). Because the stack is constitutional, "research" here resolves the **open
implementation choices** the prototype leaves to the coding agent, not the framework itself.

There were **no `NEEDS CLARIFICATION` markers** in the Technical Context — every unknown below is an
implementation decision, now resolved.

---

## D1 — Styling: how to honor "Tailwind, token-driven" while keeping live theming

- **Decision**: **Tailwind CSS v4 (CSS-first `@theme`)** layered over the prototype's evolved-M3
  token set kept as **runtime CSS custom properties**. Port the HTML `<style>` token block verbatim
  into `styles/tokens.css` (`:root` light, `.dark` dark, the type scale `.t-*`, the `.state` hover
  layer, `.scroll`, entrance keyframes). Map the semantic tokens to Tailwind utilities via
  `@theme inline { --color-surface: var(--surface); --color-on-surface: var(--on-surface); … }` so
  components use `bg-surface text-on-surface border-outline-variant` etc. Theme + accent switch at
  runtime by swapping CSS variables on the root element (`accentVars(accent, dark)` ported from
  `web-kit.jsx`), exactly as the prototype does.
- **Rationale**: The accent (4 options) × theme (light/dark) matrix recolors **the entire UI live,
  with no reload** (FR-031/032, SC-003). That is only practical if utilities resolve to CSS
  variables rather than compile-time colors. Tailwind v4's `@theme` is designed for exactly this
  (utilities backed by custom properties). This satisfies Principle II ("Tailwind driven by shared
  design tokens; ad-hoc one-off styles that bypass the token system are NOT permitted") because the
  token system *is* the variable set, and every utility traces to it.
- **Compliance note**: Inline `style={{…}}` is **reserved** for genuinely dynamic values that cannot
  be a static utility — SVG chart geometry, `color-mix(in srgb, <ramp[cat]> …)` backgrounds keyed to
  a runtime category color, `Ring`/`Bar` widths and dash offsets, and the hero gradient. Everything
  static becomes a token-backed utility. This keeps the prototype's look without re-introducing its
  all-inline approach.
- **Alternatives considered**:
  - *Tailwind v3 with `theme.extend` + CSS-var color references* — works, but v4's CSS-first model is
    cleaner for a var-driven design and is the current default. Rejected as the lesser fit.
  - *CSS Modules / vanilla CSS only* — violates the constitution's explicit Tailwind mandate.
  - *Re-derive M3 palettes per accent at build time* — defeats live switching; far more complex.

## D2 — Charts: bespoke SVG vs a charting library

- **Decision**: **Port the four hand-rolled SVG charts** (`Donut`, `TrendChart`, `CatBars`,
  `Sparkline`) from `web-charts.jsx` to typed React components. Keep their exact geometry, the
  accent-ramp colors (`buildRamp`), and the draw-in animations (stroke-dashoffset / opacity
  transitions gated by `useInView`).
- **Rationale**: The charts are ~120 lines total, fully bespoke, and **driven by the accent CSS
  variables** and custom entrance timings that a library would fight. Visual parity (SC-005) and
  "no chart settles blank" (SC-006) are easiest to guarantee by reproducing the source directly.
  Principle V (YAGNI) favors not adding a dependency for something already solved.
- **Alternatives considered**: *Recharts / visx / Chart.js* — heavier, harder to match the exact
  donut gap, dashed income line, and per-segment delays; theming through CSS vars is awkward.
  Rejected.

## D3 — Animation: CSS-first vs an animation library

- **Decision**: **CSS-first.** Port `useCountUp` (rAF easing, `prefers-reduced-motion` aware, with a
  guaranteed-settle timeout) and `useInView` (IntersectionObserver, once, reduced-motion → instant)
  from `anim.jsx`. Entrances (`fadeUp`/`fadeIn`/stagger), progress (`Bar`/`Ring` transitions), and
  spring overlays (`modalPop`/`drawerIn`/`toastIn` with `cubic-bezier(.34,1.4,.5,1)`) stay as CSS
  keyframes/transitions, ported from the HTML and `web-ui2.jsx`.
- **Rationale**: Every motion in FR-035 already exists in the prototype as CSS + two tiny hooks.
  Reduced-motion correctness (edge case "charts off-screen / reduced motion still settle to full
  state") is already handled in `anim.jsx`. Adding a library buys nothing here (Principle V).
- **Alternatives considered**: *Framer Motion* — ergonomic for orchestration, but unnecessary for
  effects CSS already delivers, and it adds bundle + a paradigm. Rejected for the baseline; noted as
  an **optional escalation** only if a specific interaction proves infeasible in CSS.

## D4 — Routing & the mock auth gate

- **Decision**: **React Router v7** (`createBrowserRouter`). Public routes `/login`, `/signup`;
  a protected **app layout** route (`/` → redirect to `/overview`) wrapping child routes
  `/overview`, `/activity`, `/analytics`, `/budgets`, `/ask-fin`, `/accounts`, `/settings`. A
  lightweight in-session `authed` boolean (in the store) gates the layout; submitting either auth
  form sets it and navigates to `/overview` (no credential check); **Log out** clears it and routes
  to `/login` (FR-040/041, US9).
- **Rationale**: The product is framed as "the dashboard you log into." URL routes give bookmarkable
  sections, working back/forward, single-click sidebar nav (SC-001), and a natural home for the auth
  gate and logout. This is the **one** justified dependency beyond the constitutional stack.
- **Alternatives considered**: *Prototype's `useState('active')` section switch* — no URLs, no deep
  links, no back button, and an awkward place to model auth. The README explicitly says recreate the
  **output**, not the prototype's structure, so upgrading to real routing is appropriate. Rejected.

## D5 — State management

- **Decision**: **A single React Context store** (`AppStore`, mirroring the prototype's `OFContext`
  + `useOF`) holding in-session domain state (`tx`, `budgets`, `goals`, `authed`), UI/overlay state
  (`openTx`, `addOpen`, `newGoalOpen`, `editBudgetCat`, `linkOpen`, `toast`), and the action set
  (`addTx`, `deleteTx`, `addGoal`, `addGoalFunds`, `setBudgetLimit`, `toast`, `login`, `logout`).
  Theme/accent live in a **separate** `ThemeProvider` so re-theming doesn't churn domain consumers.
- **Rationale**: Scope is small and the prototype already proves Context is enough. Principle V
  rejects a state library here. Splitting theme from domain keeps the live-recolor cheap.
- **Alternatives considered**: *Zustand* (nice, but unneeded), *Redux Toolkit* (overkill). Rejected.
  (Note: the global `RTK.md` in user config refers to a CLI tool — "Rust Token Killer" — **not**
  Redux Toolkit; there is no Redux mandate.)

## D6 — Persistence

- **Decision**: A `usePersistedState` hook wrapping `localStorage` for exactly two keys — `theme`
  (`light`/`dark`) and `accent` (`green`/`blue`/`violet`/`copper`). Read on init (with a safe
  try/catch + default), write on change. **No other state persists** (FR-039).
- **Rationale**: Matches the clarified persistence rule precisely; everything else resets on reload
  by design.

## D7 — Global search (functional)

- **Decision**: Topbar search opens a results dropdown/command-palette (⌘K affordance) that filters
  **transactions** (by merchant/note, case-insensitive) and **accounts** (by bank/label) from the
  in-memory data. Selecting a transaction opens the **TxDetailDrawer**; selecting an account
  navigates to **Accounts** (FR-042, SC-011, US-clarification).
- **Rationale**: Reuses the same filter logic already present in `ActivityScreen`; the notifications
  control stays presentational per the clarification.

## D8 — Currency, icons, fonts, chat

- **Decision**: Port `EGP()` as a typed `formatEGP(n, { sign, dec })` using the exact `E£` prefix and
  the `−` (U+2212) minus glyph (FR-034). Keep **Material Symbols Rounded** (variable font, FILL/wght/
  GRAD/opsz axes) via an `Icon` component, plus **Roboto** / **Roboto Mono**. Port `matchReply()` +
  `CHAT_REPLIES` for Ask Fin's scripted intents (money / afford / goal / subs / default) with a
  ~650ms typing indicator and CSS blink (FR-028, US6).
- **Rationale**: Direct ports preserve fidelity; no decisions needed beyond self-host-vs-link fonts
  (link Google Fonts in dev for parity; self-hosting via Fontsource is a later optimization, not a
  blocker).

## D9 — Responsive strategy (Principle VI / FR-043)

- **Decision**: Tailwind breakpoints with relative units.
  - **Desktop (≥1024px)**: 260px sticky sidebar + sticky 76px topbar + ≤1360px centered content;
    12-column bento.
  - **Tablet (640–1023px)**: bento collapses (e.g. 12-col → 6-col-equivalent spans); sidebar may
    become an icon rail or hide behind a toggle.
  - **Mobile (<640px)**: sidebar **replaced by a fixed bottom nav** exposing the 5 primary
    destinations (Overview, Activity, Analytics, Budgets, Ask Fin); topbar condenses (search → icon,
    Add → icon/FAB); all grids → single column; Modal → near-full-height bottom sheet; Drawer →
    bottom/right sheet; charts scale to container width (already `width="100%"` viewBox-based).
  - **All widths**: no horizontal scroll, no clipping/overlap; touch targets ≥44px; long
    merchant/account names truncate with ellipsis (already the prototype's pattern).
- **Rationale**: Directly implements the constitution's Principle VI and the FR-043 / mobile
  clarification. Exact intermediate breakpoints are tuned during implementation against the parity
  bar.

## D10 — Testing approach (Principle III)

- **Decision**: **Vitest + React Testing Library (+ jsdom)** for unit/interaction; **Playwright** for
  E2E; **@axe-core/playwright** for an a11y smoke on Overview, Activity, and an open Modal.
  **Test-first (fail before implement)** for the critical flows:
  1. Mock login & sign-up route into `/overview`; logout returns to `/login` (US9 / FR-040/041).
  2. Add-transaction wizard: Continue disabled until amount > 0; final Add disabled until merchant
     present; income skips the category step; on submit the tx appears newest-first and totals/donut
     update (US2 / FR-013/014).
  3. Delete transaction from the drawer removes it + toasts (irreversible action / FR-020).
  4. Edit budget limit updates the row + toasts (FR-025).
  5. Create goal / add funds advances progress; reaching target disables further adds (FR-026/027).
  Non-critical polish (count-up, draw-in, theming visuals, responsive reflow) is exempt from
  test-first; covered by cheap smoke assertions where valuable.
- **Rationale**: Principle III is NON-NEGOTIABLE and names exactly these categories (auth, data
  creation/modification, irreversible actions). Vitest is Vite-native; Playwright covers the
  cross-screen journeys and the responsive/bottom-nav check.

---

## Consolidated decisions

| # | Topic | Decision | Key alternative rejected |
|---|-------|----------|--------------------------|
| D1 | Styling | Tailwind v4 `@theme` over runtime M3 CSS vars; inline only for dynamic values | Tailwind v3 / CSS Modules |
| D2 | Charts | Port bespoke SVG charts | Recharts / visx / Chart.js |
| D3 | Animation | CSS keyframes + `useCountUp`/`useInView` hooks | Framer Motion (optional escalation) |
| D4 | Routing | React Router v7 + protected layout auth gate | Prototype `useState` section switch |
| D5 | State | Single Context store + separate ThemeProvider | Zustand / Redux Toolkit |
| D6 | Persistence | `localStorage` for theme + accent only | Persisting more state |
| D7 | Search | Functional palette over in-memory tx/accounts | Presentational search |
| D8 | Format/fonts/chat | Port `formatEGP`, Material Symbols, `matchReply` | — |
| D9 | Responsive | Sidebar→bottom-nav, collapsing bento, sheets | Desktop-only |
| D10 | Testing | Vitest+RTL+Playwright+axe; test-first criticals | Tests-after |

**All NEEDS CLARIFICATION resolved. Ready for Phase 1.**
