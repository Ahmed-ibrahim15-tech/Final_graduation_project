import { useInView } from '../../hooks/useInView'
import type { TrendPoint } from '../../types'

interface TrendChartProps {
  data: TrendPoint[]
  height?: number
  showIncome?: boolean
}

export function TrendChart({ data, height = 230, showIncome = true }: TrendChartProps) {
  const { ref, inView } = useInView()

  if (data.length === 0) return null

  const width = 720
  const pad = { l: 14, r: 14, t: 20, b: 30 }
  const w = width - pad.l - pad.r
  const h = height - pad.t - pad.b
  const max = Math.max(...data.map(d => Math.max(d.spent, showIncome ? d.income : 0))) * 1.18 || 1
  const x = (i: number) => pad.l + (i / (data.length - 1)) * w
  const y = (v: number) => pad.t + h - (v / max) * h
  const line = (key: 'spent' | 'income') =>
    data.map((d, i) => `${i ? 'L' : 'M'}${x(i).toFixed(1)},${y(d[key]).toFixed(1)}`).join(' ')

  const spentLine = line('spent')
  const area = `${spentLine} L${x(data.length - 1).toFixed(1)},${pad.t + h} L${x(0).toFixed(1)},${pad.t + h} Z`
  const grow = inView ? 1 : 0
  const last = data.length - 1

  return (
    <svg
      ref={ref as unknown as React.RefObject<SVGSVGElement>}
      width="100%"
      viewBox={`0 0 ${width} ${height}`}
      style={{ display: 'block', overflow: 'visible' }}
    >
      <defs>
        <linearGradient id="trendFill" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stopColor="var(--primary)" stopOpacity="0.22" />
          <stop offset="100%" stopColor="var(--primary)" stopOpacity="0" />
        </linearGradient>
      </defs>

      {/* gridlines */}
      {[0.25, 0.5, 0.75, 1].map((g, i) => (
        <line
          key={i}
          x1={pad.l} x2={width - pad.r}
          y1={pad.t + h * g} y2={pad.t + h * g}
          stroke="var(--outline-variant)" strokeWidth="1" strokeDasharray="2 5" opacity="0.7"
        />
      ))}

      <path d={area} fill="url(#trendFill)" style={{ opacity: grow, transition: 'opacity .8s ease .2s' }} />

      {showIncome && (
        <path
          d={line('income')} fill="none" stroke="var(--on-surface-faint)"
          strokeWidth="2" strokeDasharray="2 6" strokeLinecap="round"
          style={{ opacity: grow * 0.7, transition: 'opacity .8s ease .5s' }}
        />
      )}

      <path
        d={spentLine} fill="none" stroke="var(--primary)"
        strokeWidth="3.5" strokeLinecap="round" strokeLinejoin="round"
        style={{ strokeDasharray: 2000, strokeDashoffset: 2000 * (1 - grow), transition: 'stroke-dashoffset 1.2s var(--ease)' }}
      />

      {data.map((d, i) => (
        <g key={i}>
          <circle
            cx={x(i)} cy={y(d.spent)} r={i === last ? 5.5 : 3.5}
            fill="var(--primary)" stroke="var(--surface)" strokeWidth="2"
            style={{ opacity: grow, transition: `opacity .4s ease ${0.5 + i * 0.07}s` }}
          />
          <text
            x={x(i)} y={height - 8} textAnchor="middle" fontSize="12" fontFamily="Roboto"
            fill="var(--on-surface-faint)" fontWeight={i === last ? 700 : 400}
          >
            {d.m}
          </text>
        </g>
      ))}
    </svg>
  )
}
