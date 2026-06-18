import type { ReactNode, ButtonHTMLAttributes } from 'react'

type Variant = 'filled' | 'tonal' | 'outlined' | 'text'

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: Variant
  children: ReactNode
  size?: 'sm' | 'md'
}

const variantClasses: Record<Variant, string> = {
  filled:   'bg-primary text-on-primary shadow-[var(--shadow-sm)] hover:brightness-105 active:brightness-95',
  tonal:    'bg-primary-container text-on-primary-container hover:opacity-90 active:opacity-80',
  outlined: 'border border-outline-variant text-on-surface hover:bg-surface-high active:bg-surface-highest',
  text:     'text-primary hover:bg-primary-soft active:opacity-80',
}

export function Button({ variant = 'filled', children, size = 'md', className = '', ...props }: ButtonProps) {
  const base = 'inline-flex items-center justify-center gap-2 font-semibold rounded-[100px] transition-all duration-150 focus-visible:outline focus-visible:outline-2 focus-visible:outline-primary disabled:opacity-40 disabled:cursor-not-allowed whitespace-nowrap'
  const sizeClass = size === 'sm' ? 'h-[38px] px-4 t-label' : 'h-11 px-[22px] t-title'
  return (
    <button
      className={`${base} ${variantClasses[variant]} ${sizeClass} ${className}`}
      {...props}
    >
      {children}
    </button>
  )
}
