import { useState, type InputHTMLAttributes } from 'react'
import { Icon } from './Icon'

interface FieldProps extends InputHTMLAttributes<HTMLInputElement> {
  label?: string
  error?: string
  /** text prefix shown before the value, e.g. "E£" */
  leading?: string
  /** Material Symbols icon shown at the start of the field */
  leadingIcon?: string
}

export function Field({ label, error, leading, leadingIcon, className = '', id, ...props }: FieldProps) {
  const [focus, setFocus] = useState(false)
  const fieldId = id ?? (label ? `field-${label.toLowerCase().replace(/\s+/g, '-')}` : undefined)
  return (
    <div className={`flex flex-col gap-1.5 ${className}`}>
      {label && (
        <label htmlFor={fieldId} className="t-label text-on-surface-variant">
          {label}
        </label>
      )}
      <div
        className="flex items-center gap-2.5 h-[50px] px-3.5 rounded-[14px] bg-surface-container transition-colors duration-150"
        style={{ border: `1.5px solid ${focus ? 'var(--primary)' : 'var(--outline-variant)'}` }}
      >
        {leadingIcon && <Icon name={leadingIcon} size={20} color="var(--on-surface-faint)" />}
        {leading && <span className="t-body text-on-surface-faint shrink-0">{leading}</span>}
        <input
          id={fieldId}
          onFocus={() => setFocus(true)}
          onBlur={() => setFocus(false)}
          className="flex-1 min-w-0 bg-transparent border-none outline-none t-body text-on-surface placeholder:text-on-surface-faint"
          {...props}
        />
      </div>
      {error && <p className="t-bodysm text-negative">{error}</p>}
    </div>
  )
}
