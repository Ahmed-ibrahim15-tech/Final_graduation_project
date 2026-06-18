import type { ReactNode, CSSProperties } from 'react'

interface CardProps {
  children: ReactNode
  className?: string
  style?: CSSProperties
  hover?: boolean
  onClick?: () => void
}

export function Card({ children, className = '', style, hover = false, onClick }: CardProps) {
  return (
    <div
      className={`bg-surface rounded-[24px] border border-outline-variant ${hover ? 'card-hover cursor-pointer' : ''} ${onClick ? 'state' : ''} ${className}`}
      style={style}
      onClick={onClick}
    >
      {children}
    </div>
  )
}
