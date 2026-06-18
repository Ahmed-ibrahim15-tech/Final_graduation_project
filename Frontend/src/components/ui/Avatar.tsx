interface AvatarProps {
  initials: string
  size?: number
  src?: string
  className?: string
}

export function Avatar({ initials, size = 40, src, className = '' }: AvatarProps) {
  return (
    <div
      className={`rounded-[14px] flex items-center justify-center overflow-hidden bg-primary-container text-on-primary-container font-bold select-none shrink-0 ${className}`}
      style={{ width: size, height: size, fontSize: size * 0.36 }}
    >
      {src
        ? <img src={src} alt={initials} className="w-full h-full object-cover" />
        : initials
      }
    </div>
  )
}
