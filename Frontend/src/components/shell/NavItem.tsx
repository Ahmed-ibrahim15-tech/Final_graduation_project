import { NavLink } from 'react-router-dom'
import { Icon } from '../ui/Icon'

interface NavItemProps {
  to: string
  icon: string
  label: string
  badge?: boolean
  compact?: boolean
}

export function NavItem({ to, icon, label, badge = false, compact = false }: NavItemProps) {
  return (
    <NavLink
      to={to}
      className={({ isActive }) =>
        `relative flex items-center transition-all duration-200 state ${
          compact
            ? 'flex-col gap-0.5 px-3 py-2 min-w-[64px] justify-center rounded-[14px]'
            : 'gap-3.5 px-3.5 h-[46px] w-full rounded-[14px]'
        } ${
          isActive
            ? `bg-primary-container text-on-primary-container ${compact ? '' : 'font-bold'}`
            : `text-on-surface-variant hover:bg-surface-high hover:text-on-surface ${compact ? '' : 'font-medium'}`
        }`
      }
    >
      {({ isActive }) => (
        <>
          <div className="relative">
            <Icon name={icon} size={compact ? 22 : 22} fill={isActive ? 1 : 0} />
            {badge && compact && (
              <span className="absolute -top-0.5 -right-0.5 w-2 h-2 rounded-full bg-primary" />
            )}
          </div>
          <span className={compact ? 't-micro' : 'flex-1 text-left text-[14.5px]'}>{label}</span>
          {badge && !compact && (
            <span className="w-[7px] h-[7px] rounded-full bg-primary shrink-0" />
          )}
        </>
      )}
    </NavLink>
  )
}
