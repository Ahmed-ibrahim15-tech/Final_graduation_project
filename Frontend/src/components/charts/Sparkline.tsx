import { useInView } from '../../hooks/useInView'

interface SparklineProps {
  data: number[]
  width?: number
  height?: number
  color?: string
  fill?: boolean
}

export function Sparkline({ data, width = 80, height = 32, color, fill = true }: SparklineProps) {
  const { ref, inView } = useInView(0.1)

  if (data.length < 2) return null

  const min = Math.min(...data)
  const max = Math.max(...data)
  const range = max - min || 1
  const step = width / (data.length - 1)

  const points = data.map((v, i) => ({
    x: i * step,
    y: height - ((v - min) / range) * (height * 0.85) - height * 0.05,
  }))

  const pathD = points.map((p, i) => `${i === 0 ? 'M' : 'L'}${p.x.toFixed(1)},${p.y.toFixed(1)}`).join(' ')
  const fillD = `${pathD} L${width},${height} L0,${height} Z`

  return (
    <div
      ref={ref as React.RefObject<HTMLDivElement>}
      style={{ width, height, display: 'inline-block' }}
    >
      <svg width={width} height={height} viewBox={`0 0 ${width} ${height}`}>
        {fill && (
          <path
            d={fillD}
            fill={color ?? 'var(--primary)'}
            opacity={inView ? 0.15 : 0}
            style={{ transition: 'opacity .6s var(--ease)' }}
          />
        )}
        <path
          d={pathD}
          fill="none"
          stroke={color ?? 'var(--primary)'}
          strokeWidth={2.5}
          strokeLinecap="round"
          strokeLinejoin="round"
          strokeDasharray={800}
          strokeDashoffset={inView ? 0 : 800}
          style={{ transition: 'stroke-dashoffset .9s var(--ease)' }}
        />
      </svg>
    </div>
  )
}
