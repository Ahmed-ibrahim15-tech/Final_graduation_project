import { useState, useEffect } from 'react'
import { Modal } from './Modal'
import { Button } from '../ui/Button'
import { Field } from '../ui/Field'
import { Icon } from '../ui/Icon'
import { useOF } from '../../hooks/useOF'
import { GOAL_ICONS } from '../../data/mock'

interface Props {
  open: boolean
  onClose: () => void
}

export function NewGoalModal({ open, onClose }: Props) {
  const { addGoal } = useOF()
  const [name, setName] = useState('')
  const [target, setTarget] = useState('')
  const [icon, setIcon] = useState(GOAL_ICONS[0])

  useEffect(() => {
    if (open) {
      setName('')
      setTarget('')
      setIcon(GOAL_ICONS[0])
    }
  }, [open])

  const targetNum = parseFloat(target) || 0
  const canCreate = name.trim().length > 0 && targetNum > 0

  function handleCreate() {
    if (!canCreate) return
    addGoal({
      id: `g${Date.now()}`,
      name: name.trim(),
      icon,
      target: targetNum,
      saved: 0,
      color: 'primary',
    })
    onClose()
  }

  return (
    <Modal open={open} onClose={onClose} title="New Savings Goal" maxWidth={440}>
      <div className="p-6 flex flex-col gap-5">
        {/* Header */}
        <div>
          <h2 className="t-h3 text-on-surface">New Savings Goal</h2>
          <p className="t-body text-on-surface-variant mt-0.5">Set a target and track your progress</p>
        </div>

        {/* Fields */}
        <Field
          label="Goal name"
          type="text"
          placeholder="e.g. Red Sea Vacation"
          value={name}
          onChange={e => setName(e.target.value)}
        />
        <Field
          label="Target amount"
          type="number"
          min="0"
          step="500"
          placeholder="0"
          value={target}
          onChange={e => setTarget(e.target.value)}
          leading="E£"
        />

        {/* Icon picker */}
        <div>
          <p className="t-label text-on-surface-variant mb-2">Icon</p>
          <div className="grid grid-cols-5 gap-2">
            {GOAL_ICONS.map(ic => (
              <button
                key={ic}
                aria-label={ic}
                onClick={() => setIcon(ic)}
                className={`h-12 w-full rounded-[14px] flex items-center justify-center transition-all duration-150 ${
                  icon === ic
                    ? 'bg-primary-container text-on-primary-container'
                    : 'bg-surface-high text-on-surface-variant hover:bg-primary-container/50'
                }`}
              >
                <Icon name={ic} size={22} />
              </button>
            ))}
          </div>
        </div>

        {/* Actions */}
        <div className="flex gap-3 justify-end pt-1">
          <Button variant="outlined" onClick={onClose}>Cancel</Button>
          <Button disabled={!canCreate} onClick={handleCreate}>Create</Button>
        </div>
      </div>
    </Modal>
  )
}
