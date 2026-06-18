interface IconProps {
  name: string
  size?: number
  fill?: 0 | 1
  weight?: 100 | 200 | 300 | 400 | 500 | 600 | 700
  color?: string
  className?: string
}

export function Icon({ name, size = 24, fill = 0, weight = 400, color, className = '' }: IconProps) {
  return (
    <span
      className={`material-symbols-rounded select-none ${className}`}
      style={{
        fontSize: size,
        fontVariationSettings: `'FILL' ${fill}, 'wght' ${weight}, 'GRAD' 0, 'opsz' ${size}`,
        color: color ?? 'currentColor',
        lineHeight: 1,
        display: 'inline-flex',
        alignItems: 'center',
      }}
      aria-hidden="true"
    >
      {name}
    </span>
  )
}
