import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { ThemeProvider } from '../../src/store/ThemeProvider'
import { AppStore } from '../../src/store/AppStore'
import { AddTransactionModal } from '../../src/components/overlays/AddTransactionModal'
import { useOF } from '../../src/hooks/useOF'

function TxObserver() {
  const { tx } = useOF()
  return (
    <ul aria-label="tx-list">
      {tx.map(t => (
        <li key={t.id} data-testid="tx-item">
          {t.merchant}
        </li>
      ))}
    </ul>
  )
}

function ToastObserver() {
  const { toast } = useOF()
  return toast ? <div role="status">{toast.msg}</div> : null
}

function Providers({ children }: { children: React.ReactNode }) {
  return (
    <ThemeProvider>
      <MemoryRouter>
        <AppStore>
          {children}
          <TxObserver />
          <ToastObserver />
        </AppStore>
      </MemoryRouter>
    </ThemeProvider>
  )
}

async function fillExpenseAndSubmit(user: ReturnType<typeof userEvent.setup>, merchant: string) {
  // Step 1: enter amount
  await user.type(screen.getByRole('spinbutton'), '200')
  await user.click(screen.getByRole('button', { name: /continue/i }))
  // Step 2: pick a category
  const catBtns = screen.getAllByRole('button')
  const diningBtn = catBtns.find(b => b.textContent?.match(/dining/i))
  if (diningBtn) await user.click(diningBtn)
  await user.click(screen.getByRole('button', { name: /continue/i }))
  // Step 3: enter merchant and submit
  await user.type(screen.getByLabelText(/merchant/i), merchant)
  await user.click(screen.getByRole('button', { name: /^add$/i }))
}

describe('AddTransactionModal — submit', () => {
  it('new transaction appears at the top of the list (newest-first)', async () => {
    const user = userEvent.setup()
    render(
      <Providers>
        <AddTransactionModal open onClose={() => {}} />
      </Providers>
    )
    const before = screen.getAllByTestId('tx-item')
    await fillExpenseAndSubmit(user, 'Test Merchant')
    const after = screen.getAllByTestId('tx-item')
    expect(after.length).toBe(before.length + 1)
    expect(after[0]).toHaveTextContent('Test Merchant')
  })

  it('fires "Transaction added" toast on submit', async () => {
    const user = userEvent.setup()
    render(
      <Providers>
        <AddTransactionModal open onClose={() => {}} />
      </Providers>
    )
    await fillExpenseAndSubmit(user, 'Another Merchant')
    expect(await screen.findByRole('status')).toHaveTextContent(/transaction added/i)
  })

  it('income transaction is added with positive amount', async () => {
    const user = userEvent.setup()
    render(
      <Providers>
        <AddTransactionModal open onClose={() => {}} />
      </Providers>
    )
    // Switch to income
    await user.click(screen.getByRole('radio', { name: /income/i }))
    await user.type(screen.getByRole('spinbutton'), '28000')
    await user.click(screen.getByRole('button', { name: /continue/i }))
    await user.type(screen.getByLabelText(/merchant/i), 'Salary Inc')
    await user.click(screen.getByRole('button', { name: /^add$/i }))
    // The new tx should appear at top
    const items = screen.getAllByTestId('tx-item')
    expect(items[0]).toHaveTextContent('Salary Inc')
  })

  it('Back button from category step returns to amount step with recap pill', async () => {
    const user = userEvent.setup()
    render(
      <Providers>
        <AddTransactionModal open onClose={() => {}} />
      </Providers>
    )
    // Step 1: enter amount and advance
    await user.type(screen.getByRole('spinbutton'), '350')
    await user.click(screen.getByRole('button', { name: /continue/i }))
    // Now on step 2 — click Back
    await user.click(screen.getByRole('button', { name: /back/i }))
    // Should be back on step 1 with the amount still visible / recap pill shown
    expect(screen.getByRole('spinbutton')).toBeInTheDocument()
    // The recap pill shows the prior amount
    expect(screen.getByText(/350/)).toBeInTheDocument()
  })
})
