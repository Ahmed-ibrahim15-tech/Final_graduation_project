import { Icon } from '../ui/Icon'
import { Avatar } from '../ui/Avatar'
import { NavItem } from './NavItem'
import { useOF } from '../../hooks/useOF'

const NAV_MAIN = [
  { to: '/overview',  icon: 'space_dashboard', label: 'Overview' },
  { to: '/activity',  icon: 'receipt_long',    label: 'Activity' },
  { to: '/analytics', icon: 'bar_chart',       label: 'Analytics' },
  { to: '/budgets',   icon: 'savings',         label: 'Budgets' },
  { to: '/ask-fin',   icon: 'auto_awesome',    label: 'Ask Fin', badge: true },
]

const NAV_SECONDARY = [
  { to: '/accounts', icon: 'account_balance', label: 'Accounts' },
  { to: '/settings', icon: 'settings',        label: 'Settings' },
]

export function Sidebar() {
  const { user } = useOF()

  return (
    <aside className="hidden lg:flex flex-col w-[260px] shrink-0 bg-surface-low border-r border-outline-variant h-full px-4 pt-[22px] pb-4">
      {/* Brand */}
      <div className="flex items-center gap-3 px-2 pb-[22px]">
        <div
          className="w-9 h-9 rounded-[11px] flex items-center justify-center shadow-[var(--shadow-sm)]"
          style={{ background: 'var(--primary)' }}
        >
          <Icon name="account_balance_wallet" size={21} color="var(--on-primary)" fill={1} />
        </div>
        <span className="text-[20px] font-extrabold tracking-[-0.5px] text-on-surface">OpenFin</span>
      </div>

      {/* Nav */}
      <nav className="flex flex-col gap-[3px]" aria-label="Main navigation">
        {NAV_MAIN.map(item => (
          <NavItem key={item.to} {...item} />
        ))}
      </nav>

      <div className="h-px bg-outline-variant mx-2 my-4" />

      <nav className="flex flex-col gap-[3px]">
        {NAV_SECONDARY.map(item => (
          <NavItem key={item.to} {...item} />
        ))}
      </nav>

      {/* OpenFin Plus nudge */}
      <div className="mt-auto mb-3 p-4 rounded-[18px] bg-primary-soft">
        <div className="flex items-center gap-2 mb-1.5">
          <Icon name="bolt" size={18} fill={1} color="var(--primary)" />
          <span className="t-title text-on-surface">OpenFin Plus</span>
        </div>
        <p className="t-bodysm text-on-surface-variant mb-3">Unlimited accounts, deeper insights from Fin.</p>
        <button className="w-full h-[38px] rounded-full bg-primary text-on-primary t-label shadow-[var(--shadow-sm)] hover:brightness-105 transition-all">
          Upgrade
        </button>
      </div>

      {/* User card */}
      <button className="flex items-center gap-3 p-2 rounded-[16px] border border-outline-variant bg-surface state w-full text-left">
        <Avatar initials={user.initials} size={38} />
        <div className="flex-1 min-w-0">
          <p className="t-title text-on-surface truncate">{user.name}</p>
          <p className="t-bodysm text-on-surface-faint truncate">{user.email}</p>
        </div>
        <Icon name="unfold_more" size={18} color="var(--on-surface-faint)" />
      </button>
    </aside>
  )
}
