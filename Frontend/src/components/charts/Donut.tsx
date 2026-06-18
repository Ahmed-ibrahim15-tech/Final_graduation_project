import type { ReactNode } from 'react'
import { useInView } from '../../hooks/useInView'
import type { Ramp } from '../../lib/tokens'
import type { CategoryKey } from '../../types'

interface Slice {
  cat: CategoryKey
  value: number
}

interface DonutProps {
  data: Slice[]
  ramp: Ramp
  size?: number
  stroke?: number
  /** fraction of the ring left blank between slices */
  gap?: number
  centerLabel?: string
  centerValue?: string
  /** custom center content; overrides centerLabel/centerValue */
  center?: ReactNode
}

export function Donut({ data, ramp, size = 160, stroke = 24, gap = 0.02, centerLabel, centerValue, center }: DonutProps) {
  const { ref, inView } = useInView()
  const total = data.reduce((s, d) => s + d.value, 0) || 1
  const r = (size - stroke) / 2
  const circ = 2 * Math.PI * r
  const cx = size / 2

  let offset = 0
  const slices = data.map(d => {
    const frac = d.value / total
    const len = inView ? Math.max(0, (frac - gap) * circ) : 0
    const dashOffset = -offset * circ
    offset += frac
    return { ...d, len, dashOffset }
  })

  return (
    <div
      ref={ref as React.RefObject<HTMLDivElement>}
      className="relative inline-flex items-center justify-center"
      style={{ width: size, height: size }}
    >
      <svg width={size} height={size} viewBox={`0 0 ${size} ${size}`} style={{ transform: 'rotate(-90deg)' }}>
        {slices.map((slice, i) => (
          <circle
            key={slice.cat}
            cx={cx} cy={cx} r={r}
            fill="none"
            stroke={ramp[slice.cat]}
            strokeWidth={stroke}
            strokeDasharray={`${slice.len} ${circ - slice.len}`}
            strokeDashoffset={slice.dashOffset}
            strokeLinecap="round"
            style={{ transition: 'stroke-dasharray .9s var(--ease)', transitionDelay: `${i * 70}ms` }}
          />
        ))}
      </svg>
      {(center || centerLabel || centerValue) && (
        <div className="absolute inset-0 flex flex-col items-center justify-center text-center">
          {center ?? (
            <>
              {centerLabel && <span className="t-bodysm text-on-surface-faint">{centerLabel}</span>}
              {centerValue && <span className="t-h3 num text-on-surface">{centerValue}</span>}
            </>
          )}
        </div>
      )}
    </div>
  )
}
