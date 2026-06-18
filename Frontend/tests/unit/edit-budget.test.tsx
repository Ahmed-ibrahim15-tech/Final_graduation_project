import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { ThemeProvider } from '../../src/store/ThemeProvider'
import { AppStore } from '../../src/store/AppStore'
import { EditBudgetModal } from '../../src/components/overlays/EditBudgetModal'
import { useOF } from '../../src/hooks/useOF'

function ToastObserver() {
  const { toast } = useOF()
  return toast ? <div role="status">{toast.msg}</div> : null
}

function BudgetObserver() {
  const { budgets } = useOF()
  const groceries = budgets.find(b => b.cat === 'groceries')
  return <div data-testid="budget-limit">{groceries?.limit}</div>
}

function Providers({ children }: { children: React.ReactNode }) {
  return (
    <ThemeProvider>
      <MemoryRouter>
        <AppStore>
          {children}
          <BudgetObserver />
          <ToastObserver />
        </AppStore>
      </MemoryRouter>
    </ThemeProvider>
  )
}

describe('EditBudgetModal', () => {
  it('saves a new limit and fires "Budget updated" toast', async () => {
    const user = userEvent.setup()
    render(
      <Providers>
        <EditBudgetModal open cat="groceries" onClose={() => {}} />
      </Providers>
    )
    const input = screen.getByRole('spinbutton')
    await user.clear(input)
    await user.type(input, '4000')
    await user.click(screen.getByRole('button', { name: /save/i }))
    expect(screen.getByTestId('budget-limit')).toHaveTextContent('4000')
    expect(await screen.findByRole('status')).toHaveTextContent(/budget updated/i)
  })

  it('Save button is disabled when limit is 0', async () => {
    const user = userEvent.setup()
    render(
      <Providers>
        <EditBudgetModal open cat="groceries" onClose={() => {}} />
      </Providers>
    )
    const input = screen.getByRole('spinbutton')
    await user.clear(input)
    await user.type(input, '0')
    expect(screen.getByRole('button', { name: /save/i })).toBeDisabled()
  })

  it('Save button is disabled when limit is empty', async () => {
    const user = userEvent.setup()
    render(
      <Providers>
        <EditBudgetModal open cat="groceries" onClose={() => {}} />
      </Providers>
    )
    const input = screen.getByRole('spinbutton')
    await user.clear(input)
    expect(screen.getByRole('button', { name: /save/i })).toBeDisabled()
  })
})
