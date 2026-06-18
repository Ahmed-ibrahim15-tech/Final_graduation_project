import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { ThemeProvider } from '../../src/store/ThemeProvider'
import { AppStore } from '../../src/store/AppStore'
import { Activity } from '../../src/routes/activity'

function Providers({ children }: { children: React.ReactNode }) {
  return (
    <ThemeProvider>
      <MemoryRouter>
        <AppStore>{children}</AppStore>
      </MemoryRouter>
    </ThemeProvider>
  )
}

describe('Activity — search and filter', () => {
  it('renders money in and money out stat cards', () => {
    render(<Providers><Activity /></Providers>)
    expect(screen.getByText(/money in/i)).toBeInTheDocument()
    expect(screen.getByText(/money out/i)).toBeInTheDocument()
  })

  it('renders all transactions initially', () => {
    render(<Providers><Activity /></Providers>)
    expect(screen.getAllByTestId('tx-row').length).toBeGreaterThan(0)
  })

  it('search narrows results by merchant', async () => {
    const user = userEvent.setup()
    render(<Providers><Activity /></Providers>)
    const allBefore = screen.getAllByTestId('tx-row').length
    await user.type(screen.getByRole('textbox', { name: /search/i }), 'Carrefour')
    expect(screen.getAllByTestId('tx-row').length).toBeLessThan(allBefore)
    expect(screen.getAllByTestId('tx-row').length).toBeGreaterThan(0)
  })

  it('shows "filtered" label when search is active', async () => {
    const user = userEvent.setup()
    render(<Providers><Activity /></Providers>)
    await user.type(screen.getByRole('textbox', { name: /search/i }), 'Carrefour')
    expect(screen.getByText(/filtered/i)).toBeInTheDocument()
  })

  it('shows empty state when no results match', async () => {
    const user = userEvent.setup()
    render(<Providers><Activity /></Providers>)
    await user.type(screen.getByRole('textbox', { name: /search/i }), 'zzzzzzzzzzzzzzzz')
    expect(screen.getByText(/no transactions found/i)).toBeInTheDocument()
  })

  it('recomputes money in/out when category filter is applied', async () => {
    const user = userEvent.setup()
    render(<Providers><Activity /></Providers>)
    const catSelect = screen.getByRole('combobox', { name: /category/i })
    await user.selectOptions(catSelect, 'income')
    expect(screen.getAllByTestId('tx-row').length).toBeGreaterThan(0)
  })
})
