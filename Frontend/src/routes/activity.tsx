import { useState, useMemo } from 'react'
import { Screen, PageHead } from '../components/dashboard/Screen'
import { Card } from '../components/ui/Card'
import { TxRow } from '../components/dashboard/TxRow'
import { Field } from '../components/ui/Field'
import { Select } from '../components/ui/Select'
import { Button } from '../components/ui/Button'
import { Icon } from '../components/ui/Icon'
import { formatEGP } from '../lib/format'
import { CATS } from '../data/mock'
import { useOF } from '../hooks/useOF'
import type { Transaction } from '../types'

function relDate(dateStr: string): string {
  const now = new Date()
  const todayStr = now.toLocaleDateString('en-CA')
  const yest = new Date(now)
  yest.setDate(yest.getDate() - 1)
  const yesterdayStr = yest.toLocaleDateString('en-CA')
  if (dateStr === todayStr) return 'Today'
  if (dateStr === yesterdayStr) return 'Yesterday'
  const d = new Date(dateStr + 'T00:00:00')
  return d.toLocaleDateString('en-US', { weekday: 'long', month: 'long', day: 'numeric' })
}

const CAT_OPTIONS = [
  { value: '', label: 'All categories' },
  ...Object.entries(CATS).map(([k, v]) => ({ value: k, label: v.label })),
]

export function Activity() {
  const { tx, accounts, ramp, setOpenTx, setAddOpen } = useOF()
  const [search, setSearch] = useState('')
  const [catFilter, setCatFilter] = useState('')
  const [acctFilter, setAcctFilter] = useState('')

  const acctOptions = useMemo(
    () => [{ value: '', label: 'All accounts' }, ...accounts.map(a => ({ value: a.id, label: a.label }))],
    [accounts],
  )

  const filtered = useMemo(() => {
    const q = search.toLowerCase()
    return tx.filter(t => {
      if (catFilter && t.cat !== catFilter) return false
      if (acctFilter && t.acct !== acctFilter) return false
      if (q) {
        return t.merchant.toLowerCase().includes(q) || t.note.toLowerCase().includes(q)
      }
      return true
    })
  }, [tx, search, catFilter, acctFilter])

  const isFiltered = !!(search || catFilter || acctFilter)

  const moneyIn = useMemo(() => filtered.filter(t => t.amount > 0).reduce((s, t) => s + t.amount, 0), [filtered])
  const moneyOut = useMemo(() => filtered.filter(t => t.amount < 0).reduce((s, t) => s + Math.abs(t.amount), 0), [filtered])
  const net = moneyIn - moneyOut

  const grouped = useMemo(() => {
    const map = filtered.reduce<Record<string, Transaction[]>>((acc, t) => {
      ;(acc[t.date] ??= []).push(t)
      return acc
    }, {})
    return Object.entries(map).sort(([a], [b]) => b.localeCompare(a))
  }, [filtered])

  const subtitle = isFiltered ? `${filtered.length} transactions · filtered` : `${tx.length} transactions this period`

  return (
    <Screen>
      <PageHead
        title="Activity"
        subtitle={subtitle}
        action={
          <Button onClick={() => setAddOpen(true)}>
            <Icon name="add" size={18} />
            Add transaction
          </Button>
        }
      />

      {/* Money in / out / net */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-5">
        <StatCard label="Money in" value={formatEGP(moneyIn, { sign: true })} icon="south_west" color="var(--positive)" />
        <StatCard label="Money out" value={`−${formatEGP(moneyOut)}`} icon="north_east" color="var(--on-surface)" />
        <StatCard label="Net" value={formatEGP(net, { sign: true })} icon="account_balance_wallet" color={net >= 0 ? 'var(--positive)' : 'var(--negative)'} />
      </div>

      {/* Filters toolbar */}
      <div className="flex flex-col sm:flex-row gap-3 mb-5">
        <Field
          aria-label="Search transactions"
          type="text"
          leadingIcon="search"
          placeholder="Search transactions"
          value={search}
          onChange={e => setSearch(e.target.value)}
          className="flex-1"
        />
        <Select hideLabel label="Category" options={CAT_OPTIONS} value={catFilter} onChange={e => setCatFilter(e.target.value)} className="sm:w-52" />
        <Select hideLabel label="Account" options={acctOptions} value={acctFilter} onChange={e => setAcctFilter(e.target.value)} className="sm:w-48" />
      </div>

      {/* Transaction list */}
      {filtered.length === 0 ? (
        <Card className="flex flex-col items-center text-center py-16 px-6 text-on-surface-faint">
          <Icon name="search_off" size={40} />
          <p className="t-h3 text-on-surface mt-3">No transactions found</p>
          <p className="t-body mt-1">Try adjusting your filters.</p>
        </Card>
      ) : (
        <div className="flex flex-col gap-5">
          {grouped.map(([date, txs]) => {
            const dayTotal = txs.reduce((s, t) => s + t.amount, 0)
            return (
              <div key={date}>
                <div className="flex items-center justify-between px-2 pb-2">
                  <span className="t-label text-on-surface-faint">{relDate(date)}</span>
                  <span className="t-label num text-on-surface-faint">{formatEGP(dayTotal, { sign: true })}</span>
                </div>
                <Card className="px-1.5">
                  {txs.map((t, i) => (
                    <div
                      key={t.id}
                      data-testid="tx-row"
                      className={i < txs.length - 1 ? 'border-b border-hairline' : ''}
                    >
                      <TxRow tx={t} ramp={ramp} onClick={() => setOpenTx(t)} />
                    </div>
                  ))}
                </Card>
              </div>
            )
          })}
        </div>
      )}
    </Screen>
  )
}

function StatCard({ label, value, icon, color }: { label: string; value: string; icon: string; color: string }) {
  return (
    <Card className="p-[18px]">
      <div className="flex items-center gap-2.5">
        <div className="w-[38px] h-[38px] rounded-[11px] flex items-center justify-center shrink-0 bg-surface-high">
          <Icon name={icon} size={20} color={color} />
        </div>
        <div>
          <div className="t-bodysm text-on-surface-faint">{label}</div>
          <div className="t-h3 num" style={{ color }}>{value}</div>
        </div>
      </div>
    </Card>
  )
}
