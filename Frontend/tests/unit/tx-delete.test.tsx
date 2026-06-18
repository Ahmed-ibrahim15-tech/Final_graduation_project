import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { ThemeProvider } from '../../src/store/ThemeProvider'
import { AppStore } from '../../src/store/AppStore'
import { TxDetailDrawer } from '../../src/components/overlays/TxDetailDrawer'
import { useOF } from '../../src/hooks/useOF'
import { TX } from '../../src/data/mock'

function ToastObserver() {
  const { toast } = useOF()
  return toast ? <div role="status">{toast.msg}</div> : null
}

function TxObserver() {
  const { tx } = useOF()
  return (
    <ul aria-label="tx-list">
      {tx.map(t => <li key={t.id} data-testid="tx-item">{t.merchant}</li>)}
    </ul>
  )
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

describe('TxDetailDrawer — delete', () => {
  it('deleting a transaction removes it from the list', async () => {
    const user = userEvent.setup()
    const tx = TX[0]
    render(
      <Providers>
        <TxDetailDrawer open tx={tx} onClose={() => {}} />
      </Providers>
    )
    const before = screen.getAllByTestId('tx-item')
    await user.click(screen.getByRole('button', { name: /delete/i }))
    const after = screen.getAllByTestId('tx-item')
    expect(after.length).toBe(before.length - 1)
  })

  it('fires "Transaction deleted" toast on delete', async () => {
    const user = userEvent.setup()
    const tx = TX[0]
    render(
      <Providers>
        <TxDetailDrawer open tx={tx} onClose={() => {}} />
      </Providers>
    )
    await user.click(screen.getByRole('button', { name: /delete/i }))
    expect(await screen.findByRole('status')).toHaveTextContent(/transaction deleted/i)
  })
})
