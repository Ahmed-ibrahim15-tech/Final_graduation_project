import type { Transaction } from '../../types'
import { Drawer } from './Drawer'
import { Icon } from '../ui/Icon'
import { Pill } from '../ui/Pill'
import { Button } from '../ui/Button'
import { IconButton } from '../ui/IconButton'
import { formatEGP } from '../../lib/format'
import { CATS } from '../../data/mock'
import { useOF } from '../../hooks/useOF'

interface TxDetailDrawerProps {
  open: boolean
  tx: Transaction | null
  onClose: () => void
}

export function TxDetailDrawer({ open, tx, onClose }: TxDetailDrawerProps) {
  const { deleteTx, ramp, showToast, accounts } = useOF()

  const handleDelete = () => {
    if (!tx) return
    deleteTx(tx.id)
    onClose()
  }

  const cat = tx ? CATS[tx.cat] : null
  const col = tx ? ramp[tx.cat] : 'var(--primary)'
  const account = tx ? accounts.find(a => a.id === tx.acct) : null
  const isIncome = tx ? tx.amount > 0 : false
  const dateLabel = tx
    ? new Date(tx.date + 'T00:00:00').toLocaleDateString('en-US', { weekday: 'long', month: 'long', day: 'numeric', year: 'numeric' })
    : ''

  return (
    <Drawer open={open} onClose={onClose} title={tx?.merchant} width={440}>
      {tx && cat && (
        <div className="px-6 pt-5 pb-7">
          {/* Header */}
          <div className="flex items-center justify-between mb-6">
            <span className="t-label text-on-surface-faint">TRANSACTION</span>
            <IconButton icon="close" label="Close" onClick={onClose} />
          </div>

          {/* Hero */}
          <div className="flex flex-col items-center text-center gap-3.5 mb-6">
            <div
              className="w-16 h-16 rounded-[20px] flex items-center justify-center"
              style={{ background: `color-mix(in srgb, ${col} 20%, transparent)` }}
            >
              <Icon name={cat.icon} size={32} color={col} />
            </div>
            <div>
              <div className={`t-h1 num ${isIncome ? 'text-positive' : 'text-on-surface'}`}>
                {formatEGP(tx.amount, { sign: true, dec: true })}
              </div>
              <div className="t-h3 text-on-surface mt-1">{tx.merchant}</div>
              {tx.note && <div className="t-bodysm text-on-surface-faint">{tx.note}</div>}
            </div>
            <Pill tone="primary"><Icon name={cat.icon} size={14} />{cat.label}</Pill>
          </div>

          {/* Details */}
          <div className="bg-surface-low border border-outline-variant rounded-[18px] px-4 mb-[18px]">
            <DetailRow icon="event" label="Date" value={dateLabel} />
            <DetailRow icon="schedule" label="Time" value={tx.time} />
            <DetailRow icon="credit_card" label="Account" value={account ? `${account.bank} ···· ${account.last4}` : tx.acct} iconColor={account?.color} />
            <div className="flex items-center gap-3.5 py-3.5">
              <Icon name="sync_alt" size={20} color="var(--on-surface-faint)" />
              <span className="t-body flex-1 text-on-surface-variant">Status</span>
              <Pill tone="positive">Cleared</Pill>
            </div>
          </div>

          {/* Parsed SMS */}
          {tx.sms && (
            <>
              <div className="t-label text-on-surface-faint mb-2">PARSED FROM BANK SMS</div>
              <div className="bg-surface-sunken border border-outline-variant rounded-[16px] p-4 mb-[22px]">
                <div className="flex items-center gap-2 mb-2.5">
                  <Icon name="sms" size={18} color="var(--primary)" fill={1} />
                  <span className="t-label text-on-surface">{account?.sender ?? 'Bank'}</span>
                  <Pill tone="primary" className="ml-auto">auto-detected</Pill>
                </div>
                <div className="mono text-on-surface-variant" style={{ fontSize: 12.5, lineHeight: 1.6 }}>{tx.sms}</div>
              </div>
            </>
          )}

          {/* Actions */}
          <div className="flex gap-2.5">
            <Button variant="outlined" onClick={() => showToast('Split — demo only', 'splitscreen')} className="flex-1">
              <Icon name="splitscreen" size={16} />
              Split
            </Button>
            <Button variant="outlined" onClick={() => showToast('Recategorize — demo only', 'label')} className="flex-1">
              <Icon name="label" size={16} />
              Recategorize
            </Button>
            <IconButton
              icon="delete"
              label="Delete"
              onClick={handleDelete}
              className="border border-outline-variant"
              style={{ color: 'var(--negative)' }}
            />
          </div>
        </div>
      )}
    </Drawer>
  )
}

function DetailRow({ icon, label, value, iconColor }: { icon: string; label: string; value: string; iconColor?: string }) {
  return (
    <div className="flex items-center gap-3.5 py-3.5 border-b border-hairline last:border-0">
      <Icon name={icon} size={20} color={iconColor ?? 'var(--on-surface-faint)'} />
      <span className="t-body flex-1 text-on-surface-variant">{label}</span>
      <span className="t-title text-on-surface text-right">{value}</span>
    </div>
  )
}
