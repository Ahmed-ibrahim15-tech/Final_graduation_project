import type { ButtonHTMLAttributes } from 'react'
import { Icon } from './Icon'

interface IconButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  icon: string
  label: string
  size?: number
  filled?: boolean
  tonal?: boolean
}

export function IconButton({ icon, label, size = 24, filled, tonal, className = '', ...props }: IconButtonProps) {
  const base = 'inline-flex items-center justify-center w-[42px] h-[42px] rounded-[12px] transition-all duration-150 focus-visible:outline focus-visible:outline-2 focus-visible:outline-primary disabled:opacity-40 disabled:cursor-not-allowed state'
  const variant = filled
    ? 'bg-primary text-on-primary'
    : tonal
    ? 'bg-primary-container text-on-primary-container'
    : 'text-on-surface-variant hover:bg-surface-high'
  return (
    <button aria-label={label} className={`${base} ${variant} ${className}`} {...props}>
      <Icon name={icon} size={size} />
    </button>
  )
}
