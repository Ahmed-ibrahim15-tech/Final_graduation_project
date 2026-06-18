import { createContext, useContext, useEffect, type ReactNode } from 'react'
import { usePersistedState } from '../hooks/usePersistedState'
import { accentVars } from '../lib/tokens'
import type { AccentKey, ThemeMode } from '../types'

interface ThemeValue {
  theme: ThemeMode
  setDark: (dark: boolean) => void
  accent: AccentKey
  setAccent: (a: AccentKey) => void
}

const ThemeCtx = createContext<ThemeValue | null>(null)

export function ThemeProvider({ children }: { children: ReactNode }) {
  const [theme, setTheme] = usePersistedState<ThemeMode>('of-theme', 'light')
  const [accent, setAccentRaw] = usePersistedState<AccentKey>('of-accent', 'green')

  const dark = theme === 'dark'

  const applyVars = (a: AccentKey, isDark: boolean) => {
    const vars = accentVars(a, isDark)
    const root = document.documentElement
    Object.entries(vars).forEach(([k, v]) => root.style.setProperty(k, v))
    root.classList.toggle('dark', isDark)
  }

  useEffect(() => {
    applyVars(accent, dark)
  }, [accent, dark])

  const setDark = (isDark: boolean) => {
    setTheme(isDark ? 'dark' : 'light')
  }

  const setAccent = (a: AccentKey) => {
    setAccentRaw(a)
  }

  return (
    <ThemeCtx.Provider value={{ theme, setDark, accent, setAccent }}>
      {children}
    </ThemeCtx.Provider>
  )
}

export function useTheme() {
  const ctx = useContext(ThemeCtx)
  if (!ctx) throw new Error('useTheme must be inside ThemeProvider')
  return ctx
}
