import { useInView } from '../../hooks/useInView'
import { formatEGP } from '../../lib/format'
import type { Ramp } from '../../lib/tokens'
import type { CategoryKey } from '../../types'
import { CATS } from '../../data/mock'
import { Icon } from '../ui/Icon'

interface CatBarItem {
  cat: CategoryKey
  value: number
  limit?: number
}

interface CatBarsProps {
  data: CatBarItem[]
  ramp: Ramp
}

export function CatBars({ data, ramp }: CatBarsProps) {
  const { ref, inView } = useInView()
  const max = Math.max(...data.map(d => Math.max(d.value, d.limit ?? 0)))

  return (
    <div ref={ref as React.RefObject<HTMLDivElement>} className="flex flex-col gap-[18px]">
      {data.map(d => {
        const cat = CATS[d.cat]
        const pct = max > 0 ? (d.value / max) * 100 : 0
        const over = d.limit !== undefined && d.value > d.limit
        return (
          <div key={d.cat} className="flex items-center gap-3.5">
            <div
              className="w-[38px] h-[38px] rounded-[11px] flex items-center justify-center shrink-0"
              style={{ background: `color-mix(in srgb, ${ramp[d.cat]} 22%, transparent)` }}
            >
              <Icon name={cat.icon} size={20} color={ramp[d.cat]} />
            </div>
            <div className="flex-1 min-w-0">
              <div className="flex justify-between items-center mb-1.5">
                <span className="t-body text-on-surface font-medium truncate">{cat.label}</span>
                <span className={`t-label num ${over ? 'text-negative' : 'text-on-surface'}`}>
                  {formatEGP(d.value)}
                </span>
              </div>
              <div className="h-[7px] rounded-full overflow-hidden" style={{ background: 'var(--surface-container-highest)' }}>
                <div
                  className="h-full rounded-full"
                  style={{
                    width: inView ? `${Math.min(pct, 100)}%` : '0%',
                    background: over ? 'var(--negative)' : ramp[d.cat],
                    transition: 'width .8s var(--ease)',
                  }}
                />
              </div>
            </div>
          </div>
        )
      })}
    </div>
  )
}
