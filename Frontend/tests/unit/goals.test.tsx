import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { ThemeProvider } from '../../src/store/ThemeProvider'
import { AppStore } from '../../src/store/AppStore'
import { NewGoalModal } from '../../src/components/overlays/NewGoalModal'
import { useOF } from '../../src/hooks/useOF'
import { GOALS } from '../../src/data/mock'

function GoalObserver() {
  const { goals } = useOF()
  return (
    <ul aria-label="goals-list">
      {goals.map(g => (
        <li key={g.id} data-testid="goal-item">
          {g.name}
        </li>
      ))}
    </ul>
  )
}

function GoalFundCard({ goalId }: { goalId: string }) {
  const { goals, addGoalFunds } = useOF()
  const goal = goals.find(g => g.id === goalId)!
  const reached = goal.saved >= goal.target
  return (
    <div>
      <span data-testid="saved">{goal.saved}</span>
      <span data-testid="target">{goal.target}</span>
      <button
        onClick={() => addGoalFunds(goalId, 1000)}
        disabled={reached}
        aria-label="Add funds"
      >
        Add funds
      </button>
      {reached && <span data-testid="reached">Goal reached</span>}
    </div>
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
          <GoalObserver />
          <ToastObserver />
        </AppStore>
      </MemoryRouter>
    </ThemeProvider>
  )
}

const EMERGENCY_GOAL = GOALS[0]

describe('Add funds to goal', () => {
  it('adding funds advances the saved amount', async () => {
    const user = userEvent.setup()
    render(
      <Providers>
        <GoalFundCard goalId={EMERGENCY_GOAL.id} />
      </Providers>
    )
    const before = parseInt(screen.getByTestId('saved').textContent ?? '0', 10)
    await user.click(screen.getByRole('button', { name: /add funds/i }))
    const after = parseInt(screen.getByTestId('saved').textContent ?? '0', 10)
    expect(after).toBeGreaterThan(before)
  })

  it('saved amount clamps to target (cannot exceed)', async () => {
    const user = userEvent.setup()
    const almostFullGoal = { ...GOALS[1], saved: GOALS[1].target - 1 }
    function AlmostFullCard() {
      const { goals, addGoalFunds } = useOF()
      const goal = goals.find(g => g.id === GOALS[1].id)!
      return (
        <div>
          <span data-testid="saved2">{goal.saved}</span>
          <span data-testid="target2">{goal.target}</span>
          <button onClick={() => addGoalFunds(GOALS[1].id, 99999)} aria-label="Add big funds">
            Add big funds
          </button>
        </div>
      )
    }
    render(
      <Providers>
        <AlmostFullCard />
      </Providers>
    )
    await user.click(screen.getByRole('button', { name: /add big funds/i }))
    const saved = parseInt(screen.getByTestId('saved2').textContent ?? '0', 10)
    const target = parseInt(screen.getByTestId('target2').textContent ?? '0', 10)
    expect(saved).toBeLessThanOrEqual(target)
    void almostFullGoal
  })

  it('"Goal reached" is shown and add-funds is disabled when saved >= target', async () => {
    const user = userEvent.setup()
    function FullGoalCard() {
      const { goals, addGoalFunds } = useOF()
      const goal = goals.find(g => g.id === GOALS[1].id)!
      const reached = goal.saved >= goal.target
      return (
        <div>
          <span data-testid="saved3">{goal.saved}</span>
          <button
            onClick={() => addGoalFunds(GOALS[1].id, goal.target - goal.saved + 1)}
            disabled={reached}
            aria-label="Add remaining"
          >
            Add remaining
          </button>
          {reached && <span data-testid="reached">Goal reached</span>}
        </div>
      )
    }
    render(
      <Providers>
        <FullGoalCard />
      </Providers>
    )
    await user.click(screen.getByRole('button', { name: /add remaining/i }))
    expect(screen.getByTestId('reached')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /add remaining/i })).toBeDisabled()
  })
})

describe('NewGoalModal — create goal', () => {
  it('Create button is disabled when name is empty', async () => {
    const user = userEvent.setup()
    render(
      <Providers>
        <NewGoalModal open onClose={() => {}} />
      </Providers>
    )
    const targetInput = screen.getByLabelText(/target/i)
    await user.type(targetInput, '5000')
    expect(screen.getByRole('button', { name: /create/i })).toBeDisabled()
  })

  it('Create button is disabled when target is 0', async () => {
    const user = userEvent.setup()
    render(
      <Providers>
        <NewGoalModal open onClose={() => {}} />
      </Providers>
    )
    const nameInput = screen.getByLabelText(/goal name/i)
    await user.type(nameInput, 'New Car')
    expect(screen.getByRole('button', { name: /create/i })).toBeDisabled()
  })

  it('creates a goal and it appears in the list', async () => {
    const user = userEvent.setup()
    render(
      <Providers>
        <NewGoalModal open onClose={() => {}} />
      </Providers>
    )
    const nameInput = screen.getByLabelText(/goal name/i)
    const targetInput = screen.getByLabelText(/target/i)
    await user.type(nameInput, 'New Car')
    await user.clear(targetInput)
    await user.type(targetInput, '30000')
    await user.click(screen.getByRole('button', { name: /create/i }))
    expect(screen.getByText('New Car')).toBeInTheDocument()
  })
})
