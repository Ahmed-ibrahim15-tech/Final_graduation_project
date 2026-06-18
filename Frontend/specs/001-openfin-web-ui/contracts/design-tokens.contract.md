# Design-Tokens Contract — OpenFin Web UI

The visual contract every component consumes. Ported from the handoff's HTML `<style>` block and
`web-kit.jsx`. Becomes `src/styles/tokens.css` (the CSS variables, type scale, state layer,
keyframes) + `src/lib/tokens.ts` (`ACCENTS`, `accentVars`, `buildRamp`), exposed to Tailwind v4 via
`@theme inline` in `src/styles/index.css`.

**Rule (Constitution II)**: components use **token-backed Tailwind utilities**; raw `style={{…}}` is
allowed only for dynamic values (SVG geometry, runtime `color-mix` on a category color, ring/bar
widths, gradients).

## Semantic color tokens (CSS custom properties)

Defined on `:root` (light) and overridden on `.dark`. Names are stable; values differ by theme.

```
--background, --on-background
--surface, --on-surface, --on-surface-variant, --on-surface-faint
--surface-variant, --surface-sunken
--surface-container-lowest | -low | (base) | -high | -highest
--outline, --outline-variant, --hairline
--inverse-surface, --inverse-on-surface
--error, --on-error, --error-container
--positive, --negative
--primary, --on-primary, --primary-container, --on-primary-container   (accent-driven; overwritten at runtime)
--primary-soft                                                          (accent-driven)
--shadow-sm | -md | -lg
--spring  : cubic-bezier(.34,1.4,.5,1)
--ease    : cubic-bezier(.22,1,.36,1)
--hero-grad, --hero-on, --glow                                          (accent-driven hero sweep)
```

Light baseline highlights: `--background:#f6f7f3`, `--surface:#ffffff`, `--on-surface:#1a1c19`,
`--positive:#1f7a52`, `--negative:#b3261e`.
Dark baseline highlights: `--background:#101310`, `--surface:#171a16`, `--on-surface:#e1e3dc`,
`--positive:#6fd6a8`, `--negative:#ffb4ab`.

## Accent system (4 options × light/dark)

`ACCENTS` map — each accent supplies a `swatch`, plus `light`/`dark` `{ primary, on }`:

| key | label | swatch | light primary | dark primary |
|-----|-------|--------|---------------|--------------|
| `green` | Evergreen | `#00875a` | `#00875a` | `#54e0a0` |
| `blue` | Deep Sea | `#1f5fd0` | `#1f5fd0` | `#a9c7ff` |
| `violet` | Iris | `#6a45c8` | `#6a45c8` | `#cfbcff` |
| `copper` | Copper | `#9a5b1e` | `#9a5b1e` | `#ffb779` |

`accentVars(accentKey, dark)` returns inline CSS-var overrides applied to the root element:
`--primary`, `--on-primary`, `--primary-container` (`color-mix` of primary into the surface
container), `--on-primary-container`, `--primary-soft`. Swapping these **live-recolors** charts, the
category ramp, progress bars/rings, sidebar highlights, buttons, and the Fin avatar (FR-032, SC-003)
with no rebuild.

## Category color ramp (accent-derived)

`buildRamp(dark)` produces a per-`CategoryKey` color by mixing `--primary` with a neutral at
decreasing steps `[100,84,70,58,47,38,30,23,17]` in the fixed order
`income, groceries, shopping, dining, bills, transport, fun, health, transfer`. Result:
`ramp[cat] = color-mix(in srgb, var(--primary) <step>%, <neutral>)`. All chart slices, category
icons, and bars read from this ramp so they stay on-brand and recolor with the accent.

## Type scale (utility classes)

`.t-display` (44/48, -1.4px, 800) · `.t-h1` (30/36, -.8px, 700) · `.t-h2` (22/28, -.4px, 700) ·
`.t-h3` (17/24, -.2px, 600) · `.t-title` (15/20, 600) · `.t-body` (14/21, 400) ·
`.t-bodysm` (13/18, 400) · `.t-label` (12/16, .3px, 600) · `.t-micro` (11/14, .5px, 600, uppercase).
`.num` = tabular numerals. `.mono` = Roboto Mono.

## Fonts & icons

- **Roboto** (300–900) body/UI; **Roboto Mono** (400/500) for SMS text & masked numbers.
- **Material Symbols Rounded** variable font, axes `FILL 0..1, wght 100..700, GRAD, opsz 20..48`.
  Wrapped by the `Icon` component (`name`, `size`, `fill`, `weight`, `color`).

## Shape, elevation, motion

- Radii: cards `24`, modals `28`, chips/pills `100` (full), inputs `14`, icon tiles `11–13`.
- Shadows: `--shadow-sm/-md/-lg` (soft, web-native; heavier in dark).
- Entrances: `fadeUp .6s`, `fadeIn .5s`, staggered card entrances; `card-hover` lifts `-3px`.
- Overlays: `modalPop .28s var(--spring)`, `drawerIn .3s var(--ease)`, `toastIn .3s var(--spring)`.
- Charts/rings/bars: stroke-dashoffset / width transitions on `--ease`, gated by `useInView`.
- **Reduced motion**: `prefers-reduced-motion` short-circuits count-up and in-view to final state
  (no blank charts — SC-006).

## State & scroll

- `.state` interaction layer: `currentColor` overlay at `.06` hover / `.10` active.
- `.scroll`: thin themed scrollbar; content scrolls beneath the sticky topbar (FR-004).
