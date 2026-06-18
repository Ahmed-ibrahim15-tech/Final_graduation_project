interface RingProps {
  value: number
  max?: number
  size?: number
  stroke?: number
  color?: string
  track?: string
  children?: React.ReactNode
  animated?: boolean
}

export function Ring({ value, max = 100, size = 80, stroke = 8, color, track, children, animated = true }: RingProps) {
  const r = (size - stroke) / 2
  const circ = 2 * Math.PI * r
  const pct = Math.min(value / max, 1)
  const offset = circ * (1 - pct)
  const cx = size / 2

  return (
    <div className="relative inline-flex items-center justify-center" style={{ width: size, height: size }}>
      <svg width={size} height={size} viewBox={`0 0 ${size} ${size}`} style={{ transform: 'rotate(-90deg)' }}>
        <circle
          cx={cx} cy={cx} r={r}
          fill="none"
          stroke={track ?? 'var(--surface-container-highest)'}
          strokeWidth={stroke}
        />
        <circle
          cx={cx} cy={cx} r={r}
          fill="none"
          stroke={color ?? 'var(--primary)'}
          strokeWidth={stroke}
          strokeLinecap="round"
          strokeDasharray={circ}
          strokeDashoffset={offset}
          style={{ transition: animated ? 'stroke-dashoffset .8s var(--ease)' : 'none' }}
        />
      </svg>
      {children && (
        <div className="absolute inset-0 flex items-center justify-center">
          {children}
        </div>
      )}
    </div>
  )
}
