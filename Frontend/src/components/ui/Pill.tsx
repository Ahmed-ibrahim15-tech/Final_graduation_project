import type { ReactNode } from 'react'

type PillTone = 'default' | 'positive' | 'negative' | 'primary' | 'warn'

interface PillProps {
  children: ReactNode
  tone?: PillTone
  className?: string
}

const toneClasses: Record<PillTone, string> = {
  default:  'bg-surface-high text-on-surface-variant',
  positive: 'bg-[color-mix(in_srgb,var(--positive)_14%,var(--surface))] text-positive',
  negative: 'bg-[color-mix(in_srgb,var(--negative)_14%,var(--surface))] text-negative',
  primary:  'bg-primary-soft text-primary',
  warn:     'bg-[color-mix(in_srgb,var(--error)_14%,var(--surface))] text-error',
}

export function Pill({ children, tone = 'default', className = '' }: PillProps) {
  return (
    <span className={`inline-flex items-center gap-1 px-2.5 h-6 rounded-full t-label ${toneClasses[tone]} ${className}`}>
      {children}
    </span>
  )
}
