interface SegmentedProps<T extends string> {
  options: { value: T; label: string }[]
  value: T
  onChange: (v: T) => void
  className?: string
}

export function Segmented<T extends string>({ options, value, onChange, className = '' }: SegmentedProps<T>) {
  return (
    <div
      className={`inline-flex items-center gap-[3px] bg-surface-container border border-outline-variant rounded-[100px] p-[3px] ${className}`}
      role="group"
    >
      {options.map(opt => (
        <button
          key={opt.value}
          role="radio"
          aria-checked={value === opt.value}
          onClick={() => onChange(opt.value)}
          className={`px-4 h-[34px] rounded-[100px] t-label transition-all duration-200 ${
            value === opt.value
              ? 'bg-surface text-on-surface shadow-[var(--shadow-sm)]'
              : 'text-on-surface-variant hover:text-on-surface'
          }`}
        >
          {opt.label}
        </button>
      ))}
    </div>
  )
}
