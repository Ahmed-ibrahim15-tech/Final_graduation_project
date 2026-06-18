import type { Transaction } from '../../types'
import type { Ramp } from '../../lib/tokens'
import { formatEGP } from '../../lib/format'
import { Icon } from '../ui/Icon'
import { CATS } from '../../data/mock'
import { useOF } from '../../hooks/useOF'

interface TxRowProps {
  tx: Transaction
  ramp: Ramp
  onClick?: () => void
}

export function TxRow({ tx, ramp, onClick }: TxRowProps) {
  const { accounts } = useOF()
  const cat = CATS[tx.cat]
  const acct = accounts.find(a => a.id === tx.acct)
  const isIncome = tx.amount > 0
  const dateLabel = new Date(tx.date + 'T00:00:00').toLocaleDateString('en-US', { month: 'short', day: 'numeric' })

  return (
    <div
      className={`flex items-center gap-3.5 py-3 rounded-[14px] ${onClick ? 'cursor-pointer state px-2 -mx-2' : ''}`}
      onClick={onClick}
    >
      <div
        className="w-[42px] h-[42px] rounded-[12px] shrink-0 flex items-center justify-center"
        style={{ background: `color-mix(in srgb, ${ramp[tx.cat]} 20%, transparent)` }}
      >
        <Icon name={cat.icon} size={20} color={ramp[tx.cat]} />
      </div>
      <div className="flex-1 min-w-0">
        <p className="t-title text-on-surface truncate">{tx.merchant}</p>
        <p className="t-bodysm text-on-surface-faint truncate">
          {cat.label}{acct ? ` · ${acct.bank}` : ''}
        </p>
      </div>
      <div className="text-right shrink-0">
        <p className={`t-title num ${isIncome ? 'text-positive' : 'text-on-surface'}`}>
          {formatEGP(tx.amount, { sign: true })}
        </p>
        <p className="t-bodysm num text-on-surface-faint">{dateLabel}</p>
      </div>
    </div>
  )
}
