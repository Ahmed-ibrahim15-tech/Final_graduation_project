import { NavItem } from './NavItem'

const NAV_PRIMARY = [
  { to: '/overview',  icon: 'space_dashboard', label: 'Home' },
  { to: '/activity',  icon: 'receipt_long',    label: 'Activity' },
  { to: '/budgets',   icon: 'savings',         label: 'Budgets' },
  { to: '/ask-fin',   icon: 'auto_awesome',    label: 'Fin', badge: true },
  { to: '/settings',  icon: 'settings',        label: 'Settings' },
]

export function BottomNav() {
  return (
    <nav
      className="lg:hidden fixed bottom-0 inset-x-0 z-40 flex items-center justify-around bg-surface border-t border-hairline px-2"
      style={{ height: 64, paddingBottom: 'env(safe-area-inset-bottom)' }}
      aria-label="Mobile navigation"
    >
      {NAV_PRIMARY.map(item => (
        <NavItem key={item.to} compact {...item} />
      ))}
    </nav>
  )
}
