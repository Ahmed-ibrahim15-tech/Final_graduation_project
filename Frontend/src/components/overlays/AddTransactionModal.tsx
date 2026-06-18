import { useEffect, useState } from 'react'
import { Modal } from './Modal'
import { Button } from '../ui/Button'
import { Field } from '../ui/Field'
import { Segmented } from '../ui/Segmented'
import { Pill } from '../ui/Pill'
import { Icon } from '../ui/Icon'
import { useOF } from '../../hooks/useOF'
import { formatEGP } from '../../lib/format'
import { CATS } from '../../data/mock'
import type { CategoryKey } from '../../types'

type TxType = 'expense' | 'income'

const TYPE_OPTS: { value: TxType; label: string }[] = [
  { value: 'expense', label: 'Expense' },
  { value: 'income', label: 'Income' },
]

const EXPENSE_CATS: CategoryKey[] = [
  'groceries', 'dining', 'transport', 'shopping', 'bills', 'health', 'fun', 'transfer',
]

const QUICK_CHIPS = [50, 100, 200, 500, 1000, 2000]

interface Props {
  open: boolean
  onClose: () => void
}

export function AddTransactionModal({ open, onClose }: Props) {
  const { addTx, accounts } = useOF()

  const [step, setStep] = useState<1 | 2 | 3>(1)
  const [type, setType] = useState<TxType>('expense')
  const [amount, setAmount] = useState('')
  const [cat, setCat] = useState<CategoryKey>('groceries')
  const [merchant, setMerchant] = useState('')
  const [acct, setAcct] = useState(accounts[0]?.id ?? '')
  const [date, setDate] = useState('')
  const [note, setNote] = useState('')

  useEffect(() => {
    if (open) {
      setStep(1)
      setType('expense')
      setAmount('')
      setCat('groceries')
      setMerchant('')
      setAcct(accounts[0]?.id ?? '')
      setDate(new Date().toISOString().split('T')[0])
      setNote('')
    }
  }, [open, accounts])

  const amountNum = parseFloat(amount) || 0
  const totalSteps = type === 'income' ? 2 : 3
  const visualStep = step === 3 && type === 'income' ? 2 : step
  const progressPct = (visualStep / totalSteps) * 100

  const handleContinue1 = () => {
    if (type === 'income') {
      setStep(3)
    } else {
      setStep(2)
    }
  }

  const handleBack = () => {
    if (step === 3 && type === 'income') {
      setStep(1)
    } else if (step === 3) {
      setStep(2)
    } else {
      setStep(1)
    }
  }

  const handleSubmit = () => {
    addTx({
      id: `t-${Date.now()}`,
      cat: type === 'income' ? 'income' : cat,
      merchant: merchant.trim(),
      note,
      amount: type === 'income' ? amountNum : -amountNum,
      acct,
      date,
      time: new Date().toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit', hour12: false }),
      sms: '',
    })
    onClose()
  }

  return (
    <Modal open={open} onClose={onClose} title="Add transaction" maxWidth={480}>
      {/* progress bar */}
      <div className="h-1 bg-surface-high shrink-0">
        <div
          className="h-full bg-primary rounded-full transition-all duration-300"
          style={{ width: `${progressPct}%` }}
        />
      </div>

      {/* header */}
      <div className="flex items-center justify-between px-6 pt-5 pb-2 shrink-0">
        <h2 className="t-title text-on-surface font-semibold">
          {step === 1 ? 'Amount' : step === 2 ? 'Category' : 'Details'}
        </h2>
        <button
          aria-label="Close"
          onClick={onClose}
          className="w-9 h-9 flex items-center justify-center rounded-full hover:bg-surface-high transition-colors text-on-surface-variant"
        >
          <Icon name="close" size={20} />
        </button>
      </div>

      <div className="px-6 pb-6">
        {/* ── Step 1: type + amount ── */}
        {step === 1 && (
          <>
            <Segmented
              options={TYPE_OPTS}
              value={type}
              onChange={setType}
              className="w-full mb-5"
            />

            {/* amount hero display */}
            <div className="text-center my-4">
              <p className="t-h1 num text-on-surface">{amountNum > 0 ? formatEGP(amountNum) : 'E£ 0'}</p>
              <p className="t-bodysm text-on-surface-faint mt-1">
                {type === 'income' ? 'Amount received' : 'Amount to spend'}
              </p>
            </div>

            <input
              type="number"
              aria-label="Amount"
              value={amount}
              min={0}
              placeholder="0"
              onChange={e => setAmount(e.target.value)}
              onKeyDown={e => { if (e.key === 'Enter' && amountNum > 0) handleContinue1() }}
              className="w-full h-14 rounded-[14px] border border-outline-variant bg-surface px-4 num text-on-surface text-center text-2xl placeholder:text-on-surface-faint focus:outline-none focus:border-primary focus:ring-2 focus:ring-primary/20 transition-all duration-150"
            />

            {/* quick chips */}
            <div className="flex flex-wrap gap-2 mt-3">
              {QUICK_CHIPS.map(v => (
                <button
                  key={v}
                  onClick={() => setAmount(String(v))}
                  className="px-3 h-8 rounded-full bg-surface-high t-label text-on-surface-variant hover:bg-surface-highest transition-colors"
                >
                  {formatEGP(v)}
                </button>
              ))}
            </div>

            <Button className="w-full mt-6" disabled={amountNum <= 0} onClick={handleContinue1}>
              Continue
            </Button>
          </>
        )}

        {/* ── Step 2: category (expense only) ── */}
        {step === 2 && (
          <>
            {/* step 1 recap */}
            <div className="flex items-center gap-2 mb-4 flex-wrap">
              <Pill tone="primary">{type === 'income' ? '+' : '−'}{formatEGP(amountNum)}</Pill>
              <Pill>{type === 'expense' ? 'Expense' : 'Income'}</Pill>
            </div>

            <p className="t-bodysm text-on-surface-variant mb-3">Choose a category</p>

            <div className="grid grid-cols-4 gap-2">
              {EXPENSE_CATS.map(key => {
                const c = CATS[key]
                const selected = cat === key
                return (
                  <button
                    key={key}
                    onClick={() => setCat(key)}
                    className={`flex flex-col items-center gap-1.5 p-3 rounded-[16px] transition-all ${
                      selected
                        ? 'bg-primary-container text-on-primary-container'
                        : 'bg-surface-high text-on-surface-variant hover:bg-surface-highest'
                    }`}
                  >
                    <Icon name={c.icon} size={22} />
                    <span className="t-label text-center leading-tight">{c.label}</span>
                  </button>
                )
              })}
            </div>

            <div className="flex gap-3 mt-6">
              <Button variant="outlined" onClick={handleBack}>Back</Button>
              <Button className="flex-1" onClick={() => setStep(3)}>Continue</Button>
            </div>
          </>
        )}

        {/* ── Step 3: details ── */}
        {step === 3 && (
          <>
            {/* recap pills */}
            <div className="flex flex-wrap items-center gap-2 mb-4">
              <Pill tone="primary">{type === 'income' ? '+' : '−'}{formatEGP(amountNum)}</Pill>
              {type === 'expense' && (
                <Pill>
                  <Icon name={CATS[cat].icon} size={12} />
                  {CATS[cat].label}
                </Pill>
              )}
            </div>

            <div className="flex flex-col gap-4">
              <Field
                label="Merchant"
                id="merchant"
                value={merchant}
                onChange={e => setMerchant(e.target.value)}
                placeholder={type === 'income' ? 'From (e.g. Employer)' : 'Where did you spend?'}
                autoFocus
              />

              <div>
                <p className="t-label text-on-surface-variant mb-2">Account</p>
                <div className="flex flex-wrap gap-2">
                  {accounts.map(a => (
                    <button
                      key={a.id}
                      onClick={() => setAcct(a.id)}
                      className={`px-3 h-8 rounded-full t-label transition-all ${
                        acct === a.id
                          ? 'bg-primary-container text-on-primary-container'
                          : 'bg-surface-high text-on-surface-variant hover:bg-surface-highest'
                      }`}
                    >
                      {a.label}
                    </button>
                  ))}
                </div>
              </div>

              <Field
                label="Date"
                id="date"
                type="date"
                value={date}
                onChange={e => setDate(e.target.value)}
              />

              <Field
                label="Note (optional)"
                id="note"
                value={note}
                onChange={e => setNote(e.target.value)}
                placeholder="Add a note…"
              />
            </div>

            <div className="flex gap-3 mt-6">
              <Button variant="outlined" onClick={handleBack}>Back</Button>
              <Button
                className="flex-1"
                disabled={!merchant.trim()}
                onClick={handleSubmit}
              >
                Add
              </Button>
            </div>
          </>
        )}
      </div>
    </Modal>
  )
}
