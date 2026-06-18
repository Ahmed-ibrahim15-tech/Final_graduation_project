import { Screen, PageHead } from '../components/dashboard/Screen'
import { Card } from '../components/ui/Card'
import { Button } from '../components/ui/Button'
import { Icon } from '../components/ui/Icon'
import { Pill } from '../components/ui/Pill'
import { useOF } from '../hooks/useOF'
import { formatEGP } from '../lib/format'
import type { Account } from '../types'

function typeIcon(type: Account['type']): string {
  if (type === 'Wallet') return 'account_balance_wallet'
  if (type === 'Savings') return 'savings'
  return 'credit_card'
}

export function Accounts() {
  const { accounts, tx, setLinkOpen } = useOF()

  const assets = accounts.filter(a => a.balance > 0).reduce((s, a) => s + a.balance, 0)
  const liabilities = accounts.filter(a => a.balance < 0).reduce((s, a) => s + a.balance, 0)
  const netWorth = assets + liabilities

  const txCounts = tx.reduce<Record<string, number>>((acc, t) => {
    acc[t.acct] = (acc[t.acct] ?? 0) + 1
    return acc
  }, {})

  return (
    <Screen>
      <PageHead
        title="Accounts"
        subtitle={`${accounts.length} accounts linked via bank SMS`}
        action={
          <Button onClick={() => setLinkOpen(true)}>
            <Icon name="add_link" size={18} />
            Link account
          </Button>
        }
      />

      {/* Net-worth summary */}
      <Card className="p-6 mb-[22px]" style={{ background: 'var(--primary-soft)', border: '1px solid transparent' }}>
        <div className="flex items-center gap-10 flex-wrap">
          <div>
            <div className="t-label text-on-surface-variant">TOTAL NET WORTH</div>
            <div className={`num mt-1 ${netWorth < 0 ? 'text-negative' : 'text-on-surface'}`} style={{ fontSize: 40, fontWeight: 800, letterSpacing: '-1.5px' }}>
              {formatEGP(netWorth)}
            </div>
          </div>
          <div className="flex gap-9">
            <div>
              <div className="t-bodysm text-on-surface-faint">Assets</div>
              <div className="t-h2 num text-positive">{formatEGP(assets)}</div>
            </div>
            <div>
              <div className="t-bodysm text-on-surface-faint">Liabilities</div>
              <div className="t-h2 num text-negative">{formatEGP(liabilities)}</div>
            </div>
          </div>
        </div>
      </Card>

      {/* Account cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-[18px]">
        {accounts.map(acct => {
          const neg = acct.balance < 0
          return (
            <Card key={acct.id} hover className="overflow-hidden p-0">
              <div
                className="h-24 p-[18px] flex flex-col justify-between text-white"
                style={{ background: `linear-gradient(135deg, ${acct.gradient[0]}, ${acct.gradient[1]})` }}
              >
                <div className="flex items-center justify-between">
                  <span className="font-bold text-base">{acct.bank}</span>
                  <Icon name={typeIcon(acct.type)} size={22} fill={1} />
                </div>
                <div className="mono text-sm tracking-[1.5px] opacity-90">···· ···· ···· {acct.last4}</div>
              </div>
              <div className="p-[18px]">
                <div className="flex items-end justify-between gap-3">
                  <div className="min-w-0">
                    <div className="t-bodysm text-on-surface-faint">{acct.type} · {txCounts[acct.id] ?? 0} transactions</div>
                    <div className={`t-h2 num mt-0.5 ${neg ? 'text-negative' : 'text-on-surface'}`}>{formatEGP(acct.balance)}</div>
                  </div>
                  <Pill tone="primary" className="shrink-0"><Icon name="sms" size={14} />via {acct.sender}</Pill>
                </div>
              </div>
            </Card>
          )
        })}

        {/* Link another account */}
        <button
          onClick={() => setLinkOpen(true)}
          className="state card-hover rounded-[24px] border-[1.5px] border-dashed border-outline-variant flex flex-col items-center justify-center gap-3 p-8 min-h-[210px] text-on-surface-variant"
        >
          <div className="w-[54px] h-[54px] rounded-[16px] bg-primary-soft flex items-center justify-center">
            <Icon name="add" size={28} color="var(--primary)" />
          </div>
          <span className="t-title text-on-surface">Link another account</span>
          <span className="t-bodysm">Connect a bank, wallet, or card</span>
        </button>
      </div>
    </Screen>
  )
}
