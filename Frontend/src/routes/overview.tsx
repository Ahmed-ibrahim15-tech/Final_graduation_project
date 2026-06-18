import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Screen } from '../components/dashboard/Screen'
import { GridCard, CardTitle, CardLink, StatHeader } from '../components/dashboard/GridCard'
import { AccountRow } from '../components/dashboard/AccountRow'
import { TxRow } from '../components/dashboard/TxRow'
import { Donut } from '../components/charts/Donut'
import { TrendChart } from '../components/charts/TrendChart'
import { Sparkline } from '../components/charts/Sparkline'
import { Bar } from '../components/ui/Bar'
import { Ring } from '../components/ui/Ring'
import { Pill } from '../components/ui/Pill'
import { Segmented } from '../components/ui/Segmented'
import { Icon } from '../components/ui/Icon'
import { useOF } from '../hooks/useOF'
import { useCountUp } from '../hooks/useCountUp'
import { formatEGP } from '../lib/format'
import { CATS, TREND, INSIGHTS, AI_SUMMARY, CHAT_SUGGESTIONS } from '../data/mock'

type Period = 'week' | 'month' | 'year'

const PERIOD_OPTS: { value: Period; label: string }[] = [
  { value: 'week', label: 'Week' },
  { value: 'month', label: 'Month' },
  { value: 'year', label: 'Year' },
]

function greeting(): string {
  const h = new Date().getHours()
  return h < 12 ? 'Good morning' : h < 18 ? 'Good afternoon' : 'Good evening'
}

function daysLeftInMonth(): number {
  const now = new Date()
  return new Date(now.getFullYear(), now.getMonth() + 1, 0).getDate() - now.getDate()
}

const NET_SPARK = [98, 102, 99, 107, 101, 113, 126]

export function Overview() {
  const { tx, budgets, goals, accounts, ramp, user, setOpenTx, setNewGoalOpen } = useOF()
  const navigate = useNavigate()
  const [period, setPeriod] = useState<Period>('month')

  const now = new Date()
  const monthName = now.toLocaleDateString('en-US', { month: 'long' })
  const daysLeft = daysLeftInMonth()

  const netWorth = accounts.reduce((s, a) => s + a.balance, 0)
  const totalLimit = budgets.reduce((s, b) => s + b.limit, 0)
  const totalSpent = budgets.reduce((s, b) => s + b.spent, 0)
  const remaining = totalLimit - totalSpent
  const pct = Math.round((totalSpent / totalLimit) * 100)

  const incomeThisMonth = tx
    .filter(t => t.amount > 0 && t.date.startsWith(`${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`))
    .reduce((s, t) => s + t.amount, 0)
  const projectedSavings = Math.max(0, incomeThisMonth - totalSpent)
  const savePct = incomeThisMonth > 0 ? Math.round((projectedSavings / incomeThisMonth) * 100) : 0

  const donutData = budgets.map(b => ({ cat: b.cat, value: b.spent }))
  const topCats = [...donutData].sort((a, b) => b.value - a.value).slice(0, 4)

  const trendData = TREND.map((d, i) => (i === TREND.length - 1 ? { ...d, spent: totalSpent } : d))
  const prevSpent = trendData[trendData.length - 2].spent
  const trendDelta = Math.round((1 - totalSpent / prevSpent) * 100)
  const prevMonth = trendData[trendData.length - 2].m
  const netGain = Math.max(0, prevSpent - totalSpent)

  const netWorthUp = useCountUp(netWorth)
  const spentUp = useCountUp(totalSpent)

  const finInsight = INSIGHTS.find(i => i.kind === 'save') ?? INSIGHTS[0]

  return (
    <Screen>
      {/* ── Header ── */}
      <div className="flex flex-col sm:flex-row sm:items-end sm:justify-between gap-4 mb-6 flex-wrap">
        <div>
          <h1 className="t-h1 text-on-surface">{greeting()}, {user.first}</h1>
          <p className="t-body text-on-surface-faint mt-1.5">{AI_SUMMARY.body}</p>
        </div>
        <Segmented options={PERIOD_OPTS} value={period} onChange={setPeriod} className="shrink-0" />
      </div>

      {/* ── Bento grid ── */}
      <div className="grid grid-cols-2 xl:grid-cols-12 gap-5">

        {/* Row A — Net worth hero */}
        <GridCard
          hover
          padding={false}
          className="col-span-2 xl:col-span-4 relative overflow-hidden"
          style={{ background: 'var(--hero-grad)', border: 'none', color: 'var(--hero-on)' }}
        >
          <div
            className="absolute w-[200px] h-[200px] rounded-full pointer-events-none"
            style={{ background: 'rgba(255,255,255,.13)', top: -72, right: -54, animation: 'float-soft 6s ease-in-out infinite' }}
          />
          <div className="relative p-6 flex flex-col h-full">
            <div className="flex items-center gap-2.5 mb-[18px]">
              <div className="w-9 h-9 rounded-[11px] flex items-center justify-center" style={{ background: 'rgba(255,255,255,.2)' }}>
                <Icon name="account_balance" size={20} color="#fff" fill={1} />
              </div>
              <span className="t-title" style={{ color: 'rgba(255,255,255,.88)' }}>Net worth</span>
            </div>
            <p className="num leading-none" style={{ fontSize: 44, fontWeight: 800, letterSpacing: '-1.7px' }}>
              {formatEGP(netWorthUp)}
            </p>
            <div className="flex items-center justify-between mt-[18px]">
              <span
                className="inline-flex items-center gap-1 h-[26px] px-2.5 rounded-full t-label"
                style={{ background: 'rgba(255,255,255,.2)', color: '#fff' }}
              >
                <Icon name="trending_up" size={14} />+{formatEGP(netGain)}
              </span>
              <Sparkline data={NET_SPARK} width={92} height={34} color="rgba(255,255,255,.92)" fill={false} />
            </div>
          </div>
        </GridCard>

        {/* Row A — Spent this month */}
        <GridCard hover className="col-span-2 xl:col-span-4">
          <StatHeader icon="payments" label={`Spent in ${monthName}`} tone="primary" />
          <div className="flex items-baseline gap-2">
            <span className="num leading-none text-on-surface" style={{ fontSize: 42, fontWeight: 800, letterSpacing: '-1.6px' }}>
              {formatEGP(spentUp)}
            </span>
            <span className="t-body num text-on-surface-faint">/ {formatEGP(totalLimit)}</span>
          </div>
          <div className="my-4"><Bar value={totalSpent} max={totalLimit} height={10} /></div>
          <div className="flex items-center justify-between">
            <span className="t-bodysm text-on-surface-faint">{pct}% of budget used</span>
            <Pill tone="primary">{formatEGP(remaining)} left · {daysLeft} days</Pill>
          </div>
        </GridCard>

        {/* Row A — On track to save */}
        <GridCard hover className="col-span-2 xl:col-span-4">
          <StatHeader icon="savings" label="On track to save" />
          <div className="flex items-center gap-[18px]">
            <Ring value={savePct} size={86} stroke={9}>
              <span className="t-h3 num text-primary">{savePct}%</span>
            </Ring>
            <div className="flex-1 min-w-0">
              <div className="num text-on-surface" style={{ fontSize: 28, fontWeight: 800, letterSpacing: '-1px', lineHeight: 1.05 }}>
                {formatEGP(projectedSavings)}
              </div>
              <div className="t-bodysm text-on-surface-faint mt-1.5">
                projected savings this month — of {formatEGP(incomeThisMonth)} income
              </div>
            </div>
          </div>
        </GridCard>

        {/* Row B — Spending trend */}
        <GridCard hover className="col-span-2 xl:col-span-8">
          <CardTitle label="Spending trend" action={<CardLink onClick={() => navigate('/analytics')}>Analytics</CardLink>} />
          <div className="flex items-baseline gap-4 mb-1.5 flex-wrap">
            <span className="num text-on-surface" style={{ fontSize: 30, fontWeight: 800, letterSpacing: '-1px' }}>
              {formatEGP(totalSpent)}
            </span>
            <Pill tone="positive"><Icon name="trending_down" size={14} />{trendDelta}% vs {prevMonth}</Pill>
            <div className="ml-auto flex items-center gap-4">
              <span className="inline-flex items-center gap-1.5 t-bodysm text-on-surface-variant">
                <span className="w-3.5 h-[3px] rounded-full bg-primary inline-block" />Spent
              </span>
              <span className="inline-flex items-center gap-1.5 t-bodysm text-on-surface-faint">
                <span className="w-3.5 inline-block border-t-2 border-dashed border-[var(--on-surface-faint)]" />Income
              </span>
            </div>
          </div>
          <div className="mt-auto"><TrendChart data={trendData} height={230} /></div>
        </GridCard>

        {/* Row B — By category donut */}
        <GridCard hover className="col-span-2 xl:col-span-4">
          <CardTitle label="By category" />
          <div className="flex justify-center mb-[18px]">
            <Donut
              data={donutData}
              ramp={ramp}
              size={184}
              stroke={20}
              center={
                <div>
                  <div className="t-bodysm text-on-surface-faint">This month</div>
                  <div className="t-h2 num text-on-surface">{formatEGP(totalSpent)}</div>
                </div>
              }
            />
          </div>
          <div className="flex flex-col gap-3 mt-auto">
            {topCats.map(d => (
              <div key={d.cat} className="flex items-center gap-2.5">
                <span className="w-2.5 h-2.5 rounded-[3px] shrink-0" style={{ background: ramp[d.cat] }} />
                <span className="t-bodysm flex-1 text-on-surface-variant">{CATS[d.cat].label}</span>
                <span className="t-label num text-on-surface">{formatEGP(d.value)}</span>
              </div>
            ))}
          </div>
        </GridCard>

        {/* Row C — Accounts */}
        <GridCard hover pad={18} className="col-span-2 xl:col-span-4">
          <CardTitle label="Accounts" action={<CardLink onClick={() => navigate('/accounts')}>All accounts</CardLink>} />
          <div>
            {accounts.map((a, i) => (
              <div key={a.id} className={i < accounts.length - 1 ? 'border-b border-hairline' : ''}>
                <AccountRow account={a} onClick={() => navigate('/accounts')} />
              </div>
            ))}
          </div>
        </GridCard>

        {/* Row C — Recent transactions */}
        <GridCard hover pad={18} className="col-span-2 xl:col-span-5">
          <CardTitle label="Recent transactions" action={<CardLink onClick={() => navigate('/activity')}>See all</CardLink>} />
          <div>
            {tx.slice(0, 6).map((t, i) => (
              <div key={t.id} className={i < 5 ? 'border-b border-hairline' : ''}>
                <TxRow tx={t} ramp={ramp} onClick={() => setOpenTx(t)} />
              </div>
            ))}
          </div>
        </GridCard>

        {/* Row C — Fin card */}
        <GridCard className="col-span-2 xl:col-span-3" style={{ background: 'var(--primary-soft)', border: '1px solid transparent' }}>
          <div className="flex items-center gap-2.5 mb-3.5">
            <div className="w-9 h-9 rounded-full flex items-center justify-center" style={{ background: 'var(--primary)' }}>
              <Icon name="auto_awesome" size={20} fill={1} color="var(--on-primary)" />
            </div>
            <span className="t-h3 text-on-surface">Fin</span>
          </div>
          <div className="t-title text-on-surface mb-1.5">{finInsight.title}</div>
          <div className="t-bodysm text-on-surface-variant leading-relaxed">{finInsight.body}</div>
          <div className="mt-auto pt-4 flex flex-col gap-2">
            {CHAT_SUGGESTIONS.slice(0, 2).map(s => (
              <button
                key={s}
                onClick={() => navigate('/ask-fin')}
                className="text-left bg-surface border border-outline-variant rounded-[12px] px-3 py-2.5 t-bodysm text-on-surface-variant flex items-center gap-2 state"
              >
                <Icon name="arrow_outward" size={15} color="var(--primary)" />{s}
              </button>
            ))}
            <button
              onClick={() => navigate('/ask-fin')}
              className="flex items-center gap-2 h-11 pl-3.5 pr-1.5 rounded-full bg-surface border border-outline-variant mt-1"
            >
              <span className="flex-1 text-left t-bodysm text-on-surface-faint">Ask about your money…</span>
              <span className="w-8 h-8 rounded-full flex items-center justify-center shrink-0" style={{ background: 'var(--primary)' }}>
                <Icon name="arrow_upward" size={18} color="var(--on-primary)" />
              </span>
            </button>
          </div>
        </GridCard>

        {/* Row D — Category budgets */}
        <GridCard hover className="col-span-2 xl:col-span-7">
          <CardTitle label="Category budgets" action={<CardLink onClick={() => navigate('/budgets')}>Manage budgets</CardLink>} />
          <div className="flex flex-col gap-[18px]">
            {budgets.map(b => {
              const c = CATS[b.cat]
              const col = ramp[b.cat]
              const p = Math.round((b.spent / b.limit) * 100)
              const over = b.spent > b.limit
              return (
                <div key={b.cat} className="flex items-center gap-3.5">
                  <div
                    className="w-[38px] h-[38px] rounded-[11px] flex items-center justify-center shrink-0"
                    style={{ background: `color-mix(in srgb, ${col} 22%, transparent)` }}
                  >
                    <Icon name={c.icon} size={20} color={over ? 'var(--negative)' : col} />
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="flex justify-between items-baseline mb-1.5">
                      <span className="t-body text-on-surface font-medium">{c.label}</span>
                      <span className="t-bodysm num text-on-surface-faint">
                        <span className="text-on-surface font-semibold">{formatEGP(b.spent)}</span> / {formatEGP(b.limit)}
                      </span>
                    </div>
                    <Bar value={Math.min(p, 100)} color={over ? 'var(--negative)' : col} height={7} />
                  </div>
                  <span className={`t-label num text-right w-[82px] shrink-0 whitespace-nowrap ${over ? 'text-negative' : 'text-on-surface-faint'}`}>
                    {over ? `${formatEGP(b.spent - b.limit)} over` : `${formatEGP(b.limit - b.spent)} left`}
                  </span>
                </div>
              )
            })}
          </div>
        </GridCard>

        {/* Row D — Savings goals */}
        <GridCard hover className="col-span-2 xl:col-span-5">
          <CardTitle label="Savings goals" action={<CardLink onClick={() => setNewGoalOpen(true)}>New goal</CardLink>} />
          <div className="flex flex-col gap-[18px] mt-0.5">
            {goals.map(g => {
              const p = Math.round((g.saved / g.target) * 100)
              return (
                <div key={g.id} className="flex items-center gap-4">
                  <Ring value={p} size={56} stroke={6}>
                    <Icon name={g.icon} size={22} fill={1} color="var(--primary)" />
                  </Ring>
                  <div className="flex-1 min-w-0">
                    <div className="flex justify-between mb-1.5">
                      <span className="t-title text-on-surface truncate">{g.name}</span>
                      <span className="t-bodysm num text-on-surface-faint shrink-0">
                        {formatEGP(g.saved)} <span className="opacity-65">/ {formatEGP(g.target)}</span>
                      </span>
                    </div>
                    <Bar value={Math.min(p, 100)} height={7} />
                  </div>
                  <span className="t-h3 num text-primary w-11 text-right shrink-0">{p}%</span>
                </div>
              )
            })}
          </div>
        </GridCard>

      </div>
    </Screen>
  )
}
