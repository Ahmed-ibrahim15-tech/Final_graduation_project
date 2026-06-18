import { useState } from 'react'
import { Screen, PageHead } from '../components/dashboard/Screen'
import { GridCard, CardTitle } from '../components/dashboard/GridCard'
import { Donut } from '../components/charts/Donut'
import { TrendChart } from '../components/charts/TrendChart'
import { CatBars } from '../components/charts/CatBars'
import { Segmented } from '../components/ui/Segmented'
import { Pill } from '../components/ui/Pill'
import { Button } from '../components/ui/Button'
import { Icon } from '../components/ui/Icon'
import { useOF } from '../hooks/useOF'
import { useCountUp } from '../hooks/useCountUp'
import { formatEGP } from '../lib/format'
import { CATS } from '../data/mock'
import type { CategoryKey } from '../types'

const MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec']

type Period = 'week' | 'month' | 'year'

const PERIOD_OPTS: { value: Period; label: string }[] = [
  { value: 'week', label: 'Week' },
  { value: 'month', label: 'Month' },
  { value: 'year', label: 'Year' },
]

function Stat({ label, value, sub, icon }: { label: string; value: string; sub?: string; icon: string }) {
  return (
    <GridCard hover pad={20} className="col-span-2 xl:col-span-3">
      <div className="flex items-center gap-2 mb-3.5">
        <Icon name={icon} size={20} fill={1} color="var(--primary)" />
        <span className="t-label uppercase tracking-wide text-on-surface-variant">{label}</span>
      </div>
      <div className="num text-on-surface" style={{ fontSize: 28, fontWeight: 800, letterSpacing: '-1px' }}>{value}</div>
      {sub && <div className="t-bodysm text-on-surface-faint mt-1">{sub}</div>}
    </GridCard>
  )
}

export function Analytics() {
  const { tx, ramp, showToast } = useOF()
  const [period, setPeriod] = useState<Period>('month')

  const expenses = tx.filter(t => t.amount < 0)

  // spend by category (real transactions)
  const catMap = new Map<CategoryKey, number>()
  for (const t of expenses) catMap.set(t.cat, (catMap.get(t.cat) ?? 0) + Math.abs(t.amount))
  const sorted = Array.from(catMap.entries())
    .map(([cat, value]) => ({ cat, value }))
    .sort((a, b) => b.value - a.value)
  const donutData = sorted
  const total = sorted.reduce((s, d) => s + d.value, 0)
  const topCat = sorted[0]

  // monthly spent vs income, last 6 months (real transactions)
  const monthMap = new Map<string, { spent: number; income: number }>()
  for (const t of tx) {
    const ym = t.date.slice(0, 7)
    const e = monthMap.get(ym) ?? { spent: 0, income: 0 }
    if (t.amount < 0) e.spent += Math.abs(t.amount)
    else e.income += t.amount
    monthMap.set(ym, e)
  }
  const trendData = Array.from(monthMap.entries())
    .sort(([a], [b]) => a.localeCompare(b))
    .slice(-6)
    .map(([ym, v]) => ({ m: MONTHS[Number(ym.slice(5, 7)) - 1] ?? ym, spent: v.spent, income: v.income }))
  const thisMonthSpent = trendData.at(-1)?.spent ?? total
  const prevSpent = trendData.at(-2)?.spent ?? 0
  const delta = prevSpent > 0 ? Math.round((1 - thisMonthSpent / prevSpent) * 100) : 0

  const days = new Set(expenses.map(t => t.date)).size || 1
  const perDay = Math.round(total / days)

  // top merchants with their category (real transactions)
  const merchantMap = new Map<string, { amount: number; cat: CategoryKey }>()
  for (const t of expenses) {
    const cur = merchantMap.get(t.merchant)
    merchantMap.set(t.merchant, { amount: (cur?.amount ?? 0) + Math.abs(t.amount), cat: cur?.cat ?? t.cat })
  }
  const topMerchants = Array.from(merchantMap.entries())
    .map(([name, v]) => ({ name, ...v }))
    .sort((a, b) => b.amount - a.amount)
    .slice(0, 5)

  const spentUp = useCountUp(total)
  const avgUp = useCountUp(perDay)
  void period

  return (
    <Screen>
      <PageHead
        title="Analytics"
        subtitle="Understand where your money goes"
        action={
          <div className="flex flex-wrap items-center gap-3">
            <Segmented options={PERIOD_OPTS} value={period} onChange={setPeriod} />
            <Button variant="outlined" size="sm" onClick={() => showToast('Report exported — demo only', 'download')}>
              <Icon name="ios_share" size={16} />
              Export
            </Button>
          </div>
        }
      />

      <div className="grid grid-cols-2 xl:grid-cols-12 gap-5">
        <Stat label="Total spent" value={formatEGP(spentUp)} sub={`${delta}% vs last month`} icon="trending_down" />
        <Stat label="Per day" value={formatEGP(avgUp)} sub={`${days}-day average`} icon="calendar_today" />
        <Stat label="Top category" value={topCat ? CATS[topCat.cat].label : '—'} sub={topCat ? formatEGP(topCat.value) : ''} icon="emoji_events" />
        <Stat label="Transactions" value={String(tx.length)} sub="loaded" icon="receipt_long" />

        {/* Donut */}
        <GridCard hover className="col-span-2 xl:col-span-5">
          <CardTitle label="Where your money went" />
          <div className="flex justify-center my-2 mb-5">
            <Donut
              data={donutData}
              ramp={ramp}
              size={220}
              stroke={26}
              center={
                <div className="flex flex-col items-center">
                  <div className="t-bodysm text-on-surface-faint">Total spent</div>
                  <div className="t-h1 num text-on-surface">{formatEGP(total)}</div>
                  <Pill tone="positive" className="mt-1.5"><Icon name="trending_down" size={14} />{delta}% vs May</Pill>
                </div>
              }
            />
          </div>
          <div className="grid grid-cols-2 gap-x-[18px] gap-y-2.5 mt-auto">
            {donutData.map(d => (
              <div key={d.cat} className="flex items-center gap-2">
                <span className="w-2.5 h-2.5 rounded-[3px] shrink-0" style={{ background: ramp[d.cat] }} />
                <span className="t-bodysm flex-1 text-on-surface-variant truncate">{CATS[d.cat].label}</span>
                <span className="t-label num text-on-surface">{Math.round((d.value / total) * 100)}%</span>
              </div>
            ))}
          </div>
        </GridCard>

        {/* Category bars */}
        <GridCard hover className="col-span-2 xl:col-span-7">
          <CardTitle label="By category" />
          <CatBars data={sorted} ramp={ramp} />
        </GridCard>

        {/* Trend */}
        <GridCard hover className="col-span-2 xl:col-span-8">
          <CardTitle label="Spending vs income" />
          <div className="flex items-center gap-4 mb-1">
            <span className="inline-flex items-center gap-1.5 t-bodysm text-on-surface-variant">
              <span className="w-3.5 h-[3px] rounded-full bg-primary inline-block" />Spent
            </span>
            <span className="inline-flex items-center gap-1.5 t-bodysm text-on-surface-faint">
              <span className="w-3.5 inline-block border-t-2 border-dashed border-[var(--on-surface-faint)]" />Income
            </span>
          </div>
          <div className="mt-auto"><TrendChart data={trendData} height={250} /></div>
        </GridCard>

        {/* Top merchants */}
        <GridCard hover pad={18} className="col-span-2 xl:col-span-4">
          <CardTitle label="Top merchants" />
          <div>
            {topMerchants.map((m, i) => {
              const c = CATS[m.cat]
              const col = ramp[m.cat]
              return (
                <div key={m.name} className={`flex items-center gap-3.5 py-2.5 ${i < topMerchants.length - 1 ? 'border-b border-hairline' : ''}`}>
                  <div
                    className="w-10 h-10 rounded-[12px] flex items-center justify-center shrink-0"
                    style={{ background: `color-mix(in srgb, ${col} 20%, transparent)` }}
                  >
                    <Icon name={c.icon} size={20} color={col} />
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="t-title text-on-surface truncate">{m.name}</div>
                    <div className="t-bodysm text-on-surface-faint">{c.label}</div>
                  </div>
                  <span className="t-title num text-on-surface shrink-0">{formatEGP(m.amount)}</span>
                </div>
              )
            })}
          </div>
        </GridCard>
      </div>
    </Screen>
  )
}
