interface BarProps {
  value: number
  max?: number
  color?: string
  track?: string
  height?: number
  className?: string
  animated?: boolean
  label?: string
}

export function Bar({ value, max = 100, color, track, height = 8, className = '', animated = true, label }: BarProps) {
  const pct = Math.min((value / max) * 100, 100)
  return (
    <div
      className={`rounded-full overflow-hidden ${className}`}
      style={{ height, background: track ?? 'var(--surface-high)' }}
      role="progressbar"
      aria-valuenow={value}
      aria-valuemax={max}
      aria-label={label ?? 'Progress'}
    >
      <div
        className="h-full rounded-full"
        style={{
          width: `${pct}%`,
          background: color ?? 'var(--primary)',
          transition: animated ? 'width .8s var(--ease)' : 'none',
        }}
      />
    </div>
  )
}
