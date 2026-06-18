import type { SelectHTMLAttributes } from 'react'

interface SelectProps extends SelectHTMLAttributes<HTMLSelectElement> {
  label: string
  options: { value: string; label: string }[]
  /** when true, the label is used only as the accessible name (no visible label) */
  hideLabel?: boolean
}

export function Select({ label, options, hideLabel = false, className = '', id, ...props }: SelectProps) {
  const fieldId = id ?? `select-${label.toLowerCase().replace(/\s+/g, '-')}`
  return (
    <div className={`flex flex-col gap-1.5 ${className}`}>
      {!hideLabel && (
        <label htmlFor={fieldId} className="t-label text-on-surface-variant">
          {label}
        </label>
      )}
      <div className="relative">
        <select
          id={fieldId}
          aria-label={hideLabel ? label : undefined}
          className="w-full h-[50px] rounded-[14px] border-[1.5px] border-outline-variant bg-surface-container px-3.5 pr-10 t-body text-on-surface appearance-none cursor-pointer focus:outline-none focus:border-primary transition-colors duration-150"
          {...props}
        >
          {options.map(opt => (
            <option key={opt.value} value={opt.value}>{opt.label}</option>
          ))}
        </select>
        <span
          className="material-symbols-rounded absolute right-3 top-1/2 -translate-y-1/2 pointer-events-none text-on-surface-variant"
          style={{ fontSize: 20 }}
          aria-hidden="true"
        >
          expand_more
        </span>
      </div>
    </div>
  )
}
