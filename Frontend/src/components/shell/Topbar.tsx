import { useState, useEffect } from 'react'
import { Icon } from '../ui/Icon'
import { IconButton } from '../ui/IconButton'
import { GlobalSearch } from './GlobalSearch'
import { useOF } from '../../hooks/useOF'
import { useTheme } from '../../store/ThemeProvider'

export function Topbar() {
  const { setAddOpen } = useOF()
  const { theme, setDark } = useTheme()
  const isDark = theme === 'dark'
  const [searchOpen, setSearchOpen] = useState(false)

  useEffect(() => {
    const handler = (e: KeyboardEvent) => {
      if ((e.metaKey || e.ctrlKey) && e.key.toLowerCase() === 'k') {
        e.preventDefault()
        setSearchOpen(true)
      }
    }
    window.addEventListener('keydown', handler)
    return () => window.removeEventListener('keydown', handler)
  }, [])

  return (
    <>
      <header className="sticky top-0 z-30 flex items-center gap-4 px-4 sm:px-6 lg:px-9 h-[76px] bg-[color-mix(in_srgb,var(--background)_80%,transparent)] backdrop-blur-xl border-b border-outline-variant shrink-0">
        {/* Search field */}
        <button
          onClick={() => setSearchOpen(true)}
          aria-label="Open search (⌘K)"
          className="flex items-center gap-2.5 h-11 rounded-full bg-surface-container border border-outline-variant px-4 cursor-pointer text-on-surface-faint t-body text-left w-full sm:w-80 sm:max-w-[40%]"
        >
          <Icon name="search" size={20} />
          <span className="flex-1 truncate">Search transactions, accounts…</span>
          <kbd className="hidden sm:inline t-micro border border-outline-variant px-1.5 py-0.5 rounded-md">⌘K</kbd>
        </button>

        <div className="flex-1" />

        {/* Date */}
        <span className="hidden md:block t-bodysm text-on-surface-faint shrink-0">
          {new Date().toLocaleDateString('en-US', { weekday: 'long', month: 'long', day: 'numeric' })}
        </span>
        <div className="hidden md:block w-px h-6 bg-outline-variant" />

        {/* Theme toggle */}
        <IconButton
          icon={isDark ? 'light_mode' : 'dark_mode'}
          label={isDark ? 'Switch to light mode' : 'Switch to dark mode'}
          onClick={() => setDark(!isDark)}
        />

        {/* Notifications (presentational) */}
        <div className="relative">
          <IconButton icon="notifications" label="Notifications" />
          <span className="absolute top-2.5 right-2.5 w-2 h-2 rounded-full bg-negative border-2 border-surface pointer-events-none" />
        </div>

        {/* Add transaction */}
        <button
          onClick={() => setAddOpen(true)}
          aria-label="Add transaction"
          className="hidden sm:inline-flex items-center gap-2 h-[42px] px-[18px] rounded-full bg-primary text-on-primary t-label shadow-[var(--shadow-sm)] hover:brightness-105 active:brightness-95 transition-all"
        >
          <Icon name="add" size={18} />
          Add transaction
        </button>
      </header>

      <GlobalSearch open={searchOpen} onClose={() => setSearchOpen(false)} />
    </>
  )
}
