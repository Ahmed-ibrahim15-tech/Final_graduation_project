import { Icon } from './Icon'

interface SwitchProps {
  checked: boolean
  onChange: (v: boolean) => void
  label?: string
  id?: string
  'aria-label'?: string
}

export function Switch({ checked, onChange, label, id, 'aria-label': ariaLabel }: SwitchProps) {
  return (
    <label htmlFor={id} className="inline-flex items-center gap-3 cursor-pointer select-none">
      {label && <span className="t-body text-on-surface">{label}</span>}
      <button
        id={id}
        role="switch"
        type="button"
        aria-checked={checked}
        aria-label={ariaLabel}
        onClick={() => onChange(!checked)}
        className="relative shrink-0 w-[52px] h-8 rounded-full transition-all duration-200 focus-visible:outline focus-visible:outline-2 focus-visible:outline-primary"
        style={{
          background: checked ? 'var(--primary)' : 'var(--surface-container-highest)',
          border: checked ? 'none' : '2px solid var(--outline)',
        }}
      >
        <span
          className="absolute top-1/2 -translate-y-1/2 rounded-full flex items-center justify-center"
          style={{
            left: checked ? 26 : 6,
            width: checked ? 22 : 16,
            height: checked ? 22 : 16,
            background: checked ? 'var(--on-primary)' : 'var(--outline)',
            color: 'var(--primary)',
            transition: 'all .25s var(--spring)',
          }}
        >
          {checked && <Icon name="check" size={15} />}
        </span>
      </button>
    </label>
  )
}
