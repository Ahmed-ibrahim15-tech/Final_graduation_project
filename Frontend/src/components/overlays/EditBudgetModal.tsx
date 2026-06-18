import { useState, useEffect } from 'react'
import { Modal } from './Modal'
import { Button } from '../ui/Button'
import { Field } from '../ui/Field'
import { useOF } from '../../hooks/useOF'
import { CATS } from '../../data/mock'
import { formatEGP } from '../../lib/format'
import type { CategoryKey } from '../../types'

const QUICK_CHIPS = [500, 1000, 1500, 2000, 3000, 5000]

interface Props {
  open: boolean
  cat: CategoryKey | null
  onClose: () => void
}

export function EditBudgetModal({ open, cat, onClose }: Props) {
  const { budgets, setBudgetLimit } = useOF()
  const budget = cat ? budgets.find(b => b.cat === cat) : null
  const [limit, setLimit] = useState('')

  useEffect(() => {
    if (open && budget) {
      setLimit(String(budget.limit))
    }
  }, [open, budget])

  const limitNum = parseFloat(limit) || 0
  const canSave = limitNum > 0

  function handleSave() {
    if (!cat || !canSave) return
    setBudgetLimit(cat, limitNum)
    onClose()
  }

  if (!cat) return null

  const catInfo = CATS[cat]

  return (
    <Modal open={open} onClose={onClose} title="Edit Budget" maxWidth={420}>
      <div className="p-6 flex flex-col gap-5">
        {/* Header */}
        <div>
          <h2 className="t-h3 text-on-surface">Edit Budget</h2>
          <p className="t-body text-on-surface-variant mt-0.5">
            {catInfo.label} · spent {budget ? formatEGP(budget.spent) : '—'} this month
          </p>
        </div>

        {/* Limit field */}
        <Field
          label="Monthly limit"
          type="number"
          min="0"
          step="100"
          value={limit}
          onChange={e => setLimit(e.target.value)}
          leading="E£"
        />

        {/* Quick chips */}
        <div>
          <p className="t-label text-on-surface-variant mb-2">Quick set</p>
          <div className="flex flex-wrap gap-2">
            {QUICK_CHIPS.map(chip => (
              <button
                key={chip}
                onClick={() => setLimit(String(chip))}
                className={`h-8 px-4 rounded-[100px] t-label transition-all duration-150 border ${
                  limitNum === chip
                    ? 'border-primary bg-primary-container text-on-primary-container'
                    : 'border-outline-variant text-on-surface-variant hover:border-primary hover:text-primary'
                }`}
              >
                {formatEGP(chip)}
              </button>
            ))}
          </div>
        </div>

        {/* Actions */}
        <div className="flex gap-3 justify-end pt-1">
          <Button variant="outlined" onClick={onClose}>Cancel</Button>
          <Button disabled={!canSave} onClick={handleSave}>Save</Button>
        </div>
      </div>
    </Modal>
  )
}
