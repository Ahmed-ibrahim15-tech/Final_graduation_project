import type { Account } from '../../types'
import { formatEGP } from '../../lib/format'
import { Icon } from '../ui/Icon'

interface AccountRowProps {
  account: Account
  onClick?: () => void
}

function typeIcon(type: Account['type']): string {
  if (type === 'Wallet') return 'account_balance_wallet'
  if (type === 'Savings') return 'savings'
  return 'credit_card'
}

export function AccountRow({ account, onClick }: AccountRowProps) {
  const neg = account.balance < 0
  return (
    <div
      className={`flex items-center gap-3.5 py-3 rounded-[14px] ${onClick ? 'cursor-pointer state px-2 -mx-2' : ''}`}
      onClick={onClick}
    >
      <div
        className="w-[42px] h-[42px] rounded-[12px] shrink-0 flex items-center justify-center text-white"
        style={{ background: account.color }}
      >
        <Icon name={typeIcon(account.type)} size={21} fill={1} />
      </div>
      <div className="flex-1 min-w-0">
        <p className="t-title text-on-surface truncate">{account.label}</p>
        <p className="t-bodysm text-on-surface-faint truncate">{account.bank} ···· {account.last4}</p>
      </div>
      <span className={`t-h3 num shrink-0 ${neg ? 'text-negative' : 'text-on-surface'}`}>
        {formatEGP(account.balance)}
      </span>
    </div>
  )
}
