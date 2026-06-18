import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { ThemeProvider } from '../../src/store/ThemeProvider'
import { AppStore } from '../../src/store/AppStore'
import { AddTransactionModal } from '../../src/components/overlays/AddTransactionModal'

function Providers({ children }: { children: React.ReactNode }) {
  return (
    <ThemeProvider>
      <MemoryRouter>
        <AppStore>{children}</AppStore>
      </MemoryRouter>
    </ThemeProvider>
  )
}

describe('AddTransactionModal — validation', () => {
  it('Continue button is disabled when amount is 0', () => {
    render(
      <Providers>
        <AddTransactionModal open onClose={() => {}} />
      </Providers>
    )
    expect(screen.getByRole('button', { name: /continue/i })).toBeDisabled()
  })

  it('Continue becomes enabled after entering a positive amount', async () => {
    const user = userEvent.setup()
    render(
      <Providers>
        <AddTransactionModal open onClose={() => {}} />
      </Providers>
    )
    await user.type(screen.getByRole('spinbutton'), '500')
    expect(screen.getByRole('button', { name: /continue/i })).not.toBeDisabled()
  })

  it('Add button on final step is disabled until merchant is entered', async () => {
    const user = userEvent.setup()
    render(
      <Providers>
        <AddTransactionModal open onClose={() => {}} />
      </Providers>
    )
    // Step 1 → amount
    await user.type(screen.getByRole('spinbutton'), '100')
    await user.click(screen.getByRole('button', { name: /continue/i }))
    // Step 2 → pick any category
    const catBtns = screen.getAllByRole('button')
    const groceriesBtn = catBtns.find(b => b.textContent?.match(/groceries/i))
    if (groceriesBtn) await user.click(groceriesBtn)
    await user.click(screen.getByRole('button', { name: /continue/i }))
    // Step 3 → Add should be disabled (no merchant yet)
    expect(screen.getByRole('button', { name: /^add$/i })).toBeDisabled()
  })

  it('Add button becomes enabled once merchant is entered', async () => {
    const user = userEvent.setup()
    render(
      <Providers>
        <AddTransactionModal open onClose={() => {}} />
      </Providers>
    )
    await user.type(screen.getByRole('spinbutton'), '100')
    await user.click(screen.getByRole('button', { name: /continue/i }))
    const catBtns = screen.getAllByRole('button')
    const groceriesBtn = catBtns.find(b => b.textContent?.match(/groceries/i))
    if (groceriesBtn) await user.click(groceriesBtn)
    await user.click(screen.getByRole('button', { name: /continue/i }))
    await user.type(screen.getByLabelText(/merchant/i), 'Carrefour')
    expect(screen.getByRole('button', { name: /^add$/i })).not.toBeDisabled()
  })

  it('income type skips the category step', async () => {
    const user = userEvent.setup()
    render(
      <Providers>
        <AddTransactionModal open onClose={() => {}} />
      </Providers>
    )
    // Switch to income
    await user.click(screen.getByRole('radio', { name: /income/i }))
    // Enter amount and advance
    await user.type(screen.getByRole('spinbutton'), '5000')
    await user.click(screen.getByRole('button', { name: /continue/i }))
    // Should land on merchant step directly (no category grid)
    expect(screen.getByLabelText(/merchant/i)).toBeInTheDocument()
    expect(screen.queryByText(/choose a category/i)).not.toBeInTheDocument()
  })
})
