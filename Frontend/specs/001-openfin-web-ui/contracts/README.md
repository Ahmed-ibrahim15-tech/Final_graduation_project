# Contracts — OpenFin Web UI

This is a **UI-only, mock-data** build with **no backend** in scope, so there is no HTTP API contract
yet. "Contract" here means the **stable internal interfaces** that screens depend on — the seams that
keep the app component-driven, type-safe, and ready to swap mock data for a real API later
(Constitution I & IV).

Three contracts:

| File | What it pins down | Becomes |
|------|-------------------|---------|
| [`types.contract.ts`](./types.contract.ts) | Entity + data-module TypeScript shapes (the future-API resource shapes) | `src/types/index.ts` |
| [`app-store.contract.ts`](./app-store.contract.ts) | The in-session store: state + actions + the routing surface every screen consumes | `src/store/AppStore.tsx` interface |
| [`design-tokens.contract.md`](./design-tokens.contract.md) | The M3 token set, the 4-accent system, the type scale — the visual contract all components consume | `src/styles/tokens.css` + `src/lib/tokens.ts` |

**Why these are the contracts**: the data module (`types.contract.ts`) is the boundary that will
become an API client; the store (`app-store.contract.ts`) is the boundary screens render against; the
tokens (`design-tokens.contract.md`) are the boundary that guarantees live theme/accent recoloring
and cross-platform visual parity. Holding these stable lets the Activity/Analytics/Budgets/etc.
screens be built and tested independently.

These files are **planning artifacts** (reference specs). Implementation lives under `src/` and is
generated from `tasks.md`.
