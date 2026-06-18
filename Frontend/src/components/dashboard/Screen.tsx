import type { ReactNode } from 'react'

interface PageHeadProps {
  title: string
  subtitle?: string
  action?: ReactNode
}

export function PageHead({ title, subtitle, action }: PageHeadProps) {
  return (
    <div className="flex items-start justify-between gap-4 mb-6">
      <div>
        <h1 className="t-h1 text-on-surface">{title}</h1>
        {subtitle && <p className="t-body text-on-surface-variant mt-0.5">{subtitle}</p>}
      </div>
      {action && <div className="shrink-0">{action}</div>}
    </div>
  )
}

interface ScreenProps {
  children: ReactNode
  className?: string
}

export function Screen({ children, className = '' }: ScreenProps) {
  return (
    <main
      className={`flex-1 px-4 sm:px-6 lg:px-9 pt-7 pb-14 max-w-[1360px] mx-auto w-full ${className}`}
      style={{ animation: 'fadeUp .5s var(--ease) both' }}
    >
      {children}
    </main>
  )
}
