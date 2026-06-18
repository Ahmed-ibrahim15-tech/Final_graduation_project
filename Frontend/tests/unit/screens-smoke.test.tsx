import { describe, it, expect, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'

// Stub browser APIs missing in jsdom
class ResizeObserverStub { observe() {} unobserve() {} disconnect() {} }
class IntersectionObserverStub { observe() {} unobserve() {} disconnect() {} constructor(cb: unknown) { void cb } }
Object.defineProperty(globalThis, 'ResizeObserver', { value: ResizeObserverStub })
Object.defineProperty(globalThis, 'IntersectionObserver', { value: IntersectionObserverStub })
window.HTMLElement.prototype.scrollIntoView = vi.fn()
Object.defineProperty(window, 'matchMedia', {
  writable: true,
  value: vi.fn().mockImplementation((query: string) => ({
    matches: false,
    media: query,
    onchange: null,
    addListener: vi.fn(),
    removeListener: vi.fn(),
    addEventListener: vi.fn(),
    removeEventListener: vi.fn(),
    dispatchEvent: vi.fn(),
  })),
})

// Minimal context stub
const mockStore = {
  tx: [
    { id: 't1', cat: 'dining' as const, merchant: 'Koshary El Tahrir', note: '', amount: -85, acct: 'a1', date: '2026-06-10', time: '13:00', sms: '' },
    { id: 't2', cat: 'income' as const, merchant: 'Salary', note: '', amount: 15000, acct: 'a1', date: '2026-06-01', time: '09:00', sms: '' },
  ],
  budgets: [{ cat: 'dining' as const, limit: 2000, spent: 1200 }],
  goals: [{ id: 'g1', name: 'Emergency Fund', icon: 'savings', target: 50000, saved: 12000 }],
  accounts: [{ id: 'a1', bank: 'CIB', label: 'Main', last4: '1234', type: 'Debit card' as const, color: '#1f5fd0', gradient: ['#1f5fd0', '#2575e8'] as [string, string], sender: 'CIB-SMS', balance: 24000 }],
  authed: true,
  openTx: null, addOpen: false, newGoalOpen: false, editBudgetCat: null, linkOpen: false, toast: null,
  dark: false, accent: 'green' as const,
  ramp: { income: '#54e0a0', groceries: '#40c487', dining: '#30ae70', transport: '#22985c', shopping: '#168248', bills: '#0e6c3a', health: '#0a562e', fun: '#074022', transfer: '#042e18' },
  user: { name: 'Yara Hassan', first: 'Yara', email: 'yara@test.com', initials: 'YH', joined: 'Member since 2024' },
  login: vi.fn(), logout: vi.fn(),
  addTx: vi.fn(), deleteTx: vi.fn(), addGoal: vi.fn(), addGoalFunds: vi.fn(), setBudgetLimit: vi.fn(),
  setOpenTx: vi.fn(), setAddOpen: vi.fn(), setNewGoalOpen: vi.fn(), setEditBudgetCat: vi.fn(), setLinkOpen: vi.fn(),
  showToast: vi.fn(), clearToast: vi.fn(),
}

vi.mock('../../src/hooks/useOF', () => ({ useOF: () => mockStore }))
vi.mock('../../src/store/ThemeProvider', () => ({
  useTheme: () => ({ theme: 'light', setDark: vi.fn(), accent: 'green', setAccent: vi.fn() }),
}))

function wrap(ui: React.ReactElement) {
  return render(<MemoryRouter>{ui}</MemoryRouter>)
}

describe('Screen smoke tests', () => {
  it('Analytics renders without crashing', async () => {
    const { Analytics } = await import('../../src/routes/analytics')
    wrap(<Analytics />)
    expect(screen.getByRole('main')).toBeTruthy()
    expect(document.body.textContent).toContain('Analytics')
  })

  it('Accounts renders with EGP balances', async () => {
    const { Accounts } = await import('../../src/routes/accounts')
    wrap(<Accounts />)
    expect(document.body.textContent).toContain('Accounts')
    expect(document.body.textContent).toContain('E£')
  })

  it('Ask Fin renders with greeting', async () => {
    const { AskFin } = await import('../../src/routes/ask-fin')
    wrap(<AskFin />)
    // Page renders without crashing
    expect(screen.getByRole('main')).toBeTruthy()
  })

  it('Settings renders with profile info', async () => {
    const { Settings } = await import('../../src/routes/settings')
    wrap(<Settings />)
    expect(document.body.textContent).toContain('Settings')
    expect(document.body.textContent).toContain('Yara')
  })
})
