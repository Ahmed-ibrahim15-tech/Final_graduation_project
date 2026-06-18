import type { ReactNode, CSSProperties } from 'react'
import { Card } from '../ui/Card'
import { Icon } from '../ui/Icon'

interface GridCardProps {
  children: ReactNode
  className?: string
  style?: CSSProperties
  hover?: boolean
  padding?: boolean
  pad?: number
  onClick?: () => void
}

export function GridCard({ children, className = '', style, hover, padding = true, pad, onClick }: GridCardProps) {
  const padStyle = pad !== undefined ? { padding: pad } : undefined
  return (
    <Card
      className={`${padding && pad === undefined ? 'p-6' : ''} flex flex-col ${className}`}
      style={{ ...padStyle, ...style }}
      hover={hover}
      onClick={onClick}
    >
      {children}
    </Card>
  )
}

interface CardTitleProps {
  label: string
  action?: ReactNode
  className?: string
}

export function CardTitle({ label, action, className = '' }: CardTitleProps) {
  return (
    <div className={`flex items-center justify-between mb-[18px] ${className}`}>
      <span className="t-h3 text-on-surface">{label}</span>
      {action && <div className="shrink-0">{action}</div>}
    </div>
  )
}

/** Inline "Label ›" action link used in card headers */
export function CardLink({ children, onClick }: { children: ReactNode; onClick?: () => void }) {
  return (
    <button
      onClick={onClick}
      className="state inline-flex items-center gap-0.5 px-1.5 py-1 rounded-lg text-primary t-bodysm font-semibold"
    >
      {children}
      <Icon name="chevron_right" size={18} />
    </button>
  )
}

/** Icon + label header for stat tiles */
export function StatHeader({
  icon,
  label,
  tone = 'neutral',
  className = '',
}: {
  icon: string
  label: string
  tone?: 'neutral' | 'primary'
  className?: string
}) {
  return (
    <div className={`flex items-center gap-2.5 mb-4 ${className}`}>
      <div
        className="w-9 h-9 rounded-[11px] flex items-center justify-center shrink-0"
        style={{ background: tone === 'primary' ? 'var(--primary-soft)' : 'var(--surface-container-high)' }}
      >
        <Icon name={icon} size={20} fill={1} color={tone === 'primary' ? 'var(--primary)' : 'var(--on-surface-variant)'} />
      </div>
      <span className="t-title text-on-surface-variant">{label}</span>
    </div>
  )
}
