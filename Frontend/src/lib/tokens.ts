import type { AccentKey, CategoryKey } from '../types'

export const ACCENTS: Record<
  AccentKey,
  { label: string; swatch: string; light: { primary: string; on: string }; dark: { primary: string; on: string } }
> = {
  green:  { label: 'Evergreen', swatch: '#00875a', light: { primary: '#00875a', on: '#ffffff' }, dark: { primary: '#54e0a0', on: '#003824' } },
  blue:   { label: 'Deep Sea',  swatch: '#1f5fd0', light: { primary: '#1f5fd0', on: '#ffffff' }, dark: { primary: '#a9c7ff', on: '#002f6a' } },
  violet: { label: 'Iris',      swatch: '#6a45c8', light: { primary: '#6a45c8', on: '#ffffff' }, dark: { primary: '#cfbcff', on: '#330f75' } },
  copper: { label: 'Copper',    swatch: '#9a5b1e', light: { primary: '#9a5b1e', on: '#ffffff' }, dark: { primary: '#ffb779', on: '#4d2600' } },
}

/* Inline CSS-var overrides for the active accent + theme. Only the accent
   roles are set here; hero gradient / glow live in tokens.css and reference
   var(--primary) so they automatically follow the active accent. */
export function accentVars(accent: AccentKey, dark: boolean): Record<string, string> {
  const a = ACCENTS[accent]
  const { primary, on } = dark ? a.dark : a.light
  return {
    '--primary': primary,
    '--on-primary': on,
    '--primary-container': `color-mix(in srgb, ${primary} ${dark ? 24 : 16}%, var(--surface-container))`,
    '--on-primary-container': dark
      ? `color-mix(in srgb, ${primary} 78%, white)`
      : `color-mix(in srgb, ${primary} 72%, black)`,
    '--primary-soft': `color-mix(in srgb, ${primary} ${dark ? 18 : 11}%, var(--surface))`,
  }
}

export type Ramp = Record<CategoryKey, string>

const RAMP_ORDER: CategoryKey[] = [
  'income', 'groceries', 'shopping', 'dining', 'bills', 'transport', 'fun', 'health', 'transfer',
]
const RAMP_STEPS = [100, 84, 70, 58, 47, 38, 30, 23, 17]

export function buildRamp(dark: boolean): Ramp {
  // mixed against a neutral so slices stay distinguishable but on-brand
  const neutral = dark ? 'var(--surface-container-highest)' : 'var(--surface-variant)'
  return Object.fromEntries(
    RAMP_ORDER.map((cat, i) => [
      cat,
      `color-mix(in srgb, var(--primary) ${RAMP_STEPS[i]}%, ${neutral})`,
    ])
  ) as Ramp
}
