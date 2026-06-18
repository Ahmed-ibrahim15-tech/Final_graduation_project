import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, fireEvent } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { GlobalSearch } from '../../src/components/shell/GlobalSearch'

// Minimal mock for useOF
const mockSetOpenTx = vi.fn()
const mockTx = [
  {
    id: 'tx1',
    cat: 'dining' as const,
    merchant: 'Koshary El Tahrir',
    note: 'Lunch with team',
    amount: -85,
    acct: 'acc1',
    date: '2026-06-10',
    time: '13:00',
    sms: '',
  },
  {
    id: 'tx2',
    cat: 'shopping' as const,
    merchant: 'Carrefour',
    note: 'Weekly groceries',
    amount: -620,
    acct: 'acc1',
    date: '2026-06-09',
    time: '11:30',
    sms: '',
  },
]
const mockAccounts = [
  {
    id: 'acc1',
    bank: 'CIB',
    label: 'Main debit',
    last4: '1234',
    type: 'Debit card' as const,
    color: '#1f5fd0',
    gradient: ['#1f5fd0', '#2575e8'] as [string, string],
    sender: 'CIB-SMS',
    balance: 24000,
  },
]

vi.mock('../../src/hooks/useOF', () => ({
  useOF: () => ({
    tx: mockTx,
    accounts: mockAccounts,
    setOpenTx: mockSetOpenTx,
  }),
}))

function renderSearch(open = true, onClose = vi.fn()) {
  return render(
    <MemoryRouter>
      <GlobalSearch open={open} onClose={onClose} />
    </MemoryRouter>
  )
}

describe('GlobalSearch', () => {
  beforeEach(() => {
    mockSetOpenTx.mockClear()
  })

  it('renders nothing when closed', () => {
    renderSearch(false)
    expect(screen.queryByRole('dialog')).toBeNull()
  })

  it('renders search input when open', () => {
    renderSearch()
    expect(screen.getByRole('dialog')).toBeTruthy()
    expect(screen.getByPlaceholderText(/search transactions/i)).toBeTruthy()
  })

  it('shows matching transactions by merchant name', () => {
    renderSearch()
    const input = screen.getByPlaceholderText(/search transactions/i)
    fireEvent.change(input, { target: { value: 'koshary' } })
    expect(screen.getByText('Koshary El Tahrir')).toBeTruthy()
    expect(screen.queryByText('Carrefour')).toBeNull()
  })

  it('shows matching transactions by note', () => {
    renderSearch()
    const input = screen.getByPlaceholderText(/search transactions/i)
    fireEvent.change(input, { target: { value: 'groceries' } })
    expect(screen.getByText('Carrefour')).toBeTruthy()
  })

  it('shows matching accounts by bank name', () => {
    renderSearch()
    const input = screen.getByPlaceholderText(/search transactions/i)
    fireEvent.change(input, { target: { value: 'cib' } })
    expect(screen.getByText('CIB')).toBeTruthy()
  })

  it('shows empty state for no matches', () => {
    renderSearch()
    const input = screen.getByPlaceholderText(/search transactions/i)
    fireEvent.change(input, { target: { value: 'zzzzzz' } })
    expect(screen.getByText(/no results for/i)).toBeTruthy()
  })

  it('selecting a tx calls setOpenTx and onClose', () => {
    const onClose = vi.fn()
    renderSearch(true, onClose)
    const input = screen.getByPlaceholderText(/search transactions/i)
    fireEvent.change(input, { target: { value: 'koshary' } })
    const txBtn = screen.getByText('Koshary El Tahrir').closest('button')!
    fireEvent.click(txBtn)
    expect(mockSetOpenTx).toHaveBeenCalledWith(mockTx[0])
    expect(onClose).toHaveBeenCalled()
  })

  it('Escape key calls onClose', () => {
    const onClose = vi.fn()
    renderSearch(true, onClose)
    const input = screen.getByPlaceholderText(/search transactions/i)
    fireEvent.keyDown(input, { key: 'Escape' })
    expect(onClose).toHaveBeenCalled()
  })
})
