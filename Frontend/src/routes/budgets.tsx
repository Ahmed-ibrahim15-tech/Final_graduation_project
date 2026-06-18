import { Screen, PageHead } from '../components/dashboard/Screen'
import { GridCard, CardTitle, CardLink } from '../components/dashboard/GridCard'
import { Ring } from '../components/ui/Ring'
import { Pill } from '../components/ui/Pill'
import { Button } from '../components/ui/Button'
import { IconButton } from '../components/ui/IconButton'
import { Icon } from '../components/ui/Icon'
import { Bar } from '../components/ui/Bar'
import { useOF } from '../hooks/useOF'
import { formatEGP } from '../lib/format'
import { CATS, INSIGHTS } from '../data/mock'

export function Budgets() {
  const { budgets, goals, ramp, setEditBudgetCat, setNewGoalOpen, addGoalFunds } = useOF()

  const totalLimit = budgets.reduce((s, b) => s + b.limit, 0)
  const totalSpent = budgets.reduce((s, b) => s + b.spent, 0)
  const pct = totalLimit > 0 ? Math.round((totalSpent / totalLimit) * 100) : 0
  const over = totalSpent > totalLimit
  const monthName = new Date().toLocaleDateString('en-US', { month: 'long' }).toUpperCase()

  const finReads = INSIGHTS.slice(0, 3)

  return (
    <Screen>
      <PageHead
        title="Budgets & goals"
        subtitle="Set limits and save toward what matters"
        action={
          <Button onClick={() => setNewGoalOpen(true)}>
            <Icon name="flag" size={18} />
            New goal
          </Button>
        }
      />

      <div className="grid grid-cols-2 xl:grid-cols-12 gap-5">
        {/* Overall ring */}
        <GridCard hover className="col-span-2 xl:col-span-5" style={{ background: 'var(--primary-soft)', border: '1px solid transparent' }}>
          <div className="flex items-center gap-6">
            <Ring value={pct} size={120} stroke={12} color={over ? 'var(--negative)' : 'var(--primary)'}>
              <div className="text-center">
                <div className="t-h1 num text-on-surface">{pct}%</div>
                <div className="t-bodysm text-on-surface-faint">used</div>
              </div>
            </Ring>
            <div className="flex-1 min-w-0">
              <div className="t-label text-on-surface-variant">{monthName} BUDGET</div>
              <div className="num text-on-surface my-1" style={{ fontSize: 32, fontWeight: 800, letterSpacing: '-1px' }}>{formatEGP(totalSpent)}</div>
              <div className="t-body text-on-surface-variant">of {formatEGP(totalLimit)} budget</div>
              <Pill tone={over ? 'negative' : 'positive'} className="mt-2.5">
                <Icon name={over ? 'warning' : 'check_circle'} size={14} />
                {over ? `${formatEGP(totalSpent - totalLimit)} over` : `${formatEGP(totalLimit - totalSpent)} left`}
              </Pill>
            </div>
          </div>
        </GridCard>

        {/* Fin's read */}
        <GridCard hover className="col-span-2 xl:col-span-7">
          <div className="flex items-center gap-2.5 mb-3">
            <div className="w-9 h-9 rounded-full flex items-center justify-center" style={{ background: 'var(--primary)' }}>
              <Icon name="auto_awesome" size={20} fill={1} color="var(--on-primary)" />
            </div>
            <span className="t-h3 text-on-surface">Fin's read on your budgets</span>
          </div>
          <div className="flex flex-col gap-2.5">
            {finReads.map(ins => {
              const negative = ins.kind === 'alert'
              return (
                <div key={ins.id} className="flex items-center gap-3 px-3 py-2.5 rounded-[12px] bg-surface-low">
                  <Icon name={ins.icon} size={20} color={negative ? 'var(--negative)' : 'var(--primary)'} />
                  <span className="t-body text-on-surface-variant">{ins.body}</span>
                </div>
              )
            })}
          </div>
        </GridCard>

        {/* Category budgets */}
        <GridCard hover className="col-span-2 xl:col-span-7">
          <CardTitle label="Category budgets" />
          <div className="flex flex-col gap-[18px]">
            {budgets.map(b => {
              const cat = CATS[b.cat]
              const col = ramp[b.cat]
              const p = b.limit > 0 ? Math.round((b.spent / b.limit) * 100) : 0
              const isOver = b.spent > b.limit
              return (
                <div key={b.cat} className="flex items-center gap-3.5">
                  <div
                    className="w-10 h-10 rounded-[12px] flex items-center justify-center shrink-0"
                    style={{ background: `color-mix(in srgb, ${col} 22%, transparent)` }}
                  >
                    <Icon name={cat.icon} size={21} color={isOver ? 'var(--negative)' : col} />
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="flex justify-between items-baseline mb-1.5">
                      <span className="t-title text-on-surface">{cat.label}</span>
                      <span className="t-bodysm num text-on-surface-faint">
                        <span className="text-on-surface font-semibold">{formatEGP(b.spent)}</span> / {formatEGP(b.limit)}
                      </span>
                    </div>
                    <Bar value={Math.min(p, 100)} color={isOver ? 'var(--negative)' : col} height={7} />
                  </div>
                  <IconButton
                    icon="tune"
                    label={`Edit ${cat.label} budget`}
                    size={20}
                    onClick={() => setEditBudgetCat(b.cat)}
                    className="border border-outline-variant"
                  />
                </div>
              )
            })}
          </div>
        </GridCard>

        {/* Savings goals */}
        <GridCard hover className="col-span-2 xl:col-span-5">
          <CardTitle label="Savings goals" action={<CardLink onClick={() => setNewGoalOpen(true)}>New goal</CardLink>} />
          <div className="flex flex-col gap-4">
            {goals.map(g => {
              const p = g.target > 0 ? Math.round((g.saved / g.target) * 100) : 0
              const done = g.saved >= g.target
              return (
                <div key={g.id} className="p-3.5 rounded-[16px] bg-surface-low">
                  <div className="flex items-center gap-3.5 mb-3">
                    <Ring value={Math.min(p, 100)} size={52} stroke={6}>
                      <Icon name={g.icon} size={20} fill={1} color="var(--primary)" />
                    </Ring>
                    <div className="flex-1 min-w-0">
                      <div className="t-title text-on-surface truncate">{g.name}</div>
                      <div className="t-bodysm num text-on-surface-faint">{formatEGP(g.saved)} of {formatEGP(g.target)}</div>
                    </div>
                    <span className="t-h3 num text-primary">{p}%</span>
                  </div>
                  <Bar value={Math.min(p, 100)} height={7} />
                  <div className="flex gap-2 mt-3">
                    <Button
                      variant="tonal"
                      size="sm"
                      disabled={done}
                      onClick={() => addGoalFunds(g.id, 500)}
                      className="flex-1"
                    >
                      {!done && <Icon name="add" size={16} />}
                      {done ? 'Goal reached' : 'Add E£500'}
                    </Button>
                  </div>
                </div>
              )
            })}
          </div>
        </GridCard>
      </div>
    </Screen>
  )
}
