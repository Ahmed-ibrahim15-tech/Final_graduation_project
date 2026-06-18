<!-- SPECKIT START -->
## Active feature: 001-openfin-web-ui — OpenFin Web (Personal Finance Dashboard, UI)

Read the current plan and its design artifacts before implementing:

- Plan: `specs/001-openfin-web-ui/plan.md`
- Spec: `specs/001-openfin-web-ui/spec.md`
- Research (tech decisions): `specs/001-openfin-web-ui/research.md`
- Data model: `specs/001-openfin-web-ui/data-model.md`
- Contracts: `specs/001-openfin-web-ui/contracts/` (types, app-store, design-tokens)
- Quickstart / validation: `specs/001-openfin-web-ui/quickstart.md`

**Stack** (constitution-fixed): React 19 + Vite + TypeScript + Tailwind CSS v4. Added: React Router
v7. No charting/animation/state libraries (bespoke SVG charts, CSS + rAF/IntersectionObserver hooks,
Context store — see research.md). **Scope**: web UI only, mock data only — no backend, no real auth,
no persistence except theme + accent (localStorage). Source design handoff: `web/OpenFin Web.html`
(M3 token system, 4 accents × light/dark).

Honor the constitution (`.specify/memory/constitution.md`): token-driven Tailwind (no ad-hoc styles),
accessible components, **test-first for critical flows** (auth, add/delete tx, edit budget, goals),
fully responsive (sidebar → bottom nav on mobile).
<!-- SPECKIT END -->
