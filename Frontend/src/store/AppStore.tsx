import {
  createContext, useContext, useReducer, useCallback, useRef, useEffect,
  type ReactNode,
} from 'react'
import { useNavigate } from 'react-router-dom'
import { useTheme } from './ThemeProvider'
import { buildRamp } from '../lib/tokens'
import {
  tokenStore, authApi, accountApi, categoryApi, txApi, budgetApi, goalApi, userApi,
  AuthExpiredError,
} from '../lib/api'
import {
  buildCategoryBridge, mapAccount, mapTransaction, mapBudget, mapGoal, mapUser,
  clampLabel, PLACEHOLDER_USER, type CategoryBridge,
} from '../lib/mappers'
import type {
  Transaction, Budget, SavingsGoal, Account, CategoryKey, User, AccentKey,
} from '../types'
import type { Ramp } from '../lib/tokens'

/* ---- Toast ---- */
interface ToastState { msg: string; icon: string; key: number }

/* ---- Store state ---- */
interface State {
  tx: Transaction[]
  budgets: Budget[]
  goals: SavingsGoal[]
  accounts: Account[]
  user: User
  authed: boolean
  booting: boolean
  loading: boolean
  openTx: Transaction | null
  addOpen: boolean
  newGoalOpen: boolean
  editBudgetCat: CategoryKey | null
  linkOpen: boolean
  toast: ToastState | null
}

interface CoreData {
  tx: Transaction[]
  budgets: Budget[]
  goals: SavingsGoal[]
  accounts: Account[]
}

type Action =
  | { type: 'HYDRATE'; data: CoreData; user?: User }
  | { type: 'RESET' }
  | { type: 'SET_BOOTING'; v: boolean }
  | { type: 'SET_LOADING'; v: boolean }
  | { type: 'ADD_TX'; tx: Transaction }
  | { type: 'DELETE_TX'; id: string }
  | { type: 'ADD_GOAL'; goal: SavingsGoal }
  | { type: 'ADD_GOAL_FUNDS'; id: string; amt: number }
  | { type: 'SET_BUDGET_LIMIT'; cat: CategoryKey; limit: number }
  | { type: 'SET_OPEN_TX'; tx: Transaction | null }
  | { type: 'SET_ADD_OPEN'; v: boolean }
  | { type: 'SET_NEW_GOAL_OPEN'; v: boolean }
  | { type: 'SET_EDIT_BUDGET_CAT'; cat: CategoryKey | null }
  | { type: 'SET_LINK_OPEN'; v: boolean }
  | { type: 'SET_AUTHED'; v: boolean }
  | { type: 'TOAST'; msg: string; icon: string; key: number }
  | { type: 'CLEAR_TOAST' }

const initialState: State = {
  tx: [],
  budgets: [],
  goals: [],
  accounts: [],
  user: PLACEHOLDER_USER,
  authed: false,
  booting: true,
  loading: false,
  openTx: null,
  addOpen: false,
  newGoalOpen: false,
  editBudgetCat: null,
  linkOpen: false,
  toast: null,
}

function reducer(state: State, action: Action): State {
  switch (action.type) {
    case 'HYDRATE':
      return {
        ...state,
        tx: action.data.tx,
        budgets: action.data.budgets,
        goals: action.data.goals,
        accounts: action.data.accounts,
        user: action.user ?? state.user,
      }
    case 'RESET':
      return { ...initialState, booting: false }
    case 'SET_BOOTING': return { ...state, booting: action.v }
    case 'SET_LOADING': return { ...state, loading: action.v }
    case 'ADD_TX':
      return { ...state, tx: [action.tx, ...state.tx], addOpen: false }
    case 'DELETE_TX':
      return { ...state, tx: state.tx.filter(t => t.id !== action.id), openTx: null }
    case 'ADD_GOAL':
      return { ...state, goals: [...state.goals, action.goal], newGoalOpen: false }
    case 'ADD_GOAL_FUNDS':
      return {
        ...state,
        goals: state.goals.map(g =>
          g.id === action.id ? { ...g, saved: Math.min(g.saved + action.amt, g.target) } : g
        ),
      }
    case 'SET_BUDGET_LIMIT':
      return {
        ...state,
        budgets: state.budgets.map(b => (b.cat === action.cat ? { ...b, limit: action.limit } : b)),
        editBudgetCat: null,
      }
    case 'SET_OPEN_TX':    return { ...state, openTx: action.tx }
    case 'SET_ADD_OPEN':   return { ...state, addOpen: action.v }
    case 'SET_NEW_GOAL_OPEN': return { ...state, newGoalOpen: action.v }
    case 'SET_EDIT_BUDGET_CAT': return { ...state, editBudgetCat: action.cat }
    case 'SET_LINK_OPEN':  return { ...state, linkOpen: action.v }
    case 'SET_AUTHED':     return { ...state, authed: action.v }
    case 'TOAST':          return { ...state, toast: { msg: action.msg, icon: action.icon, key: action.key } }
    case 'CLEAR_TOAST':    return { ...state, toast: null }
    default: return state
  }
}

/* ---- Context ---- */
export interface AppStoreValue extends State {
  login: (email: string, password: string) => Promise<void>
  logout: () => void
  refresh: () => Promise<void>
  addTx: (t: Transaction) => void
  deleteTx: (id: string) => void
  addGoal: (g: SavingsGoal) => void
  addGoalFunds: (id: string, amt: number) => void
  setBudgetLimit: (cat: CategoryKey, limit: number) => void
  linkAccount: (bank: string) => void
  setOpenTx: (t: Transaction | null) => void
  setAddOpen: (v: boolean) => void
  setNewGoalOpen: (v: boolean) => void
  setEditBudgetCat: (c: CategoryKey | null) => void
  setLinkOpen: (v: boolean) => void
  showToast: (msg: string, icon?: string) => void
  clearToast: () => void
  ramp: Ramp
  dark: boolean
  accent: AccentKey
}

const AppCtx = createContext<AppStoreValue | null>(null)

export function AppStore({ children }: { children: ReactNode }) {
  const [state, dispatch] = useReducer(reducer, initialState)
  const navigate = useNavigate()
  const { theme, accent } = useTheme()
  const dark = theme === 'dark'
  const ramp = buildRamp(dark)
  const toastTimerRef = useRef<ReturnType<typeof setTimeout>>(undefined)
  const toastKeyRef = useRef(0)

  // Reference data used inside async callbacks (not render state).
  const bridgeRef = useRef<CategoryBridge | null>(null)
  const budgetIdByCatRef = useRef<Record<string, string>>({})

  const showToast = useCallback((msg: string, icon = 'check_circle') => {
    if (toastTimerRef.current) clearTimeout(toastTimerRef.current)
    const key = ++toastKeyRef.current
    dispatch({ type: 'TOAST', msg, icon, key })
    toastTimerRef.current = setTimeout(() => dispatch({ type: 'CLEAR_TOAST' }), 3500)
  }, [])

  /* ---- data loading ---- */
  const ensureBridge = useCallback(async (): Promise<CategoryBridge> => {
    if (bridgeRef.current) return bridgeRef.current
    const [income, expense] = await Promise.all([categoryApi.list('income'), categoryApi.list('expense')])
    const bridge = buildCategoryBridge([...income, ...expense])
    bridgeRef.current = bridge
    return bridge
  }, [])

  const fetchCore = useCallback(async (bridge: CategoryBridge): Promise<CoreData> => {
    const [accs, txs, buds, gls] = await Promise.all([
      accountApi.list(), txApi.list(), budgetApi.list(), goalApi.list(),
    ])
    const idByCat: Record<string, string> = {}
    const budgets = buds.map(b => {
      const mapped = mapBudget(b, bridge)
      idByCat[mapped.cat] = b._id
      return mapped
    })
    budgetIdByCatRef.current = idByCat
    return {
      accounts: accs.map(mapAccount),
      tx: txs.map(t => mapTransaction(t, bridge)),
      budgets,
      goals: gls.map(mapGoal),
    }
  }, [])

  // Refetch authoritative data after a write (silent — keeps the optimistic UI smooth).
  const syncWrite = useCallback(async () => {
    try {
      const bridge = await ensureBridge()
      const data = await fetchCore(bridge)
      dispatch({ type: 'HYDRATE', data })
    } catch {
      /* leave optimistic state in place; next refresh reconciles */
    }
  }, [ensureBridge, fetchCore])

  const loadAll = useCallback(async () => {
    const bridge = await ensureBridge()
    const [data, user] = await Promise.all([
      fetchCore(bridge),
      userApi.profile().then(mapUser).catch(() => PLACEHOLDER_USER),
    ])
    dispatch({ type: 'HYDRATE', data, user })
  }, [ensureBridge, fetchCore])

  const refresh = useCallback(async () => {
    dispatch({ type: 'SET_LOADING', v: true })
    try {
      await loadAll()
    } catch (e) {
      if (e instanceof AuthExpiredError) {
        dispatch({ type: 'RESET' })
        navigate('/login')
      }
    } finally {
      dispatch({ type: 'SET_LOADING', v: false })
    }
  }, [loadAll, navigate])

  /* ---- session restore on first mount ---- */
  useEffect(() => {
    let alive = true
    ;(async () => {
      if (!tokenStore.access) {
        if (alive) dispatch({ type: 'SET_BOOTING', v: false })
        return
      }
      try {
        await loadAll()
        if (alive) dispatch({ type: 'SET_AUTHED', v: true })
      } catch (e) {
        if (e instanceof AuthExpiredError) tokenStore.clear()
        if (alive) dispatch({ type: 'SET_AUTHED', v: false })
      } finally {
        if (alive) dispatch({ type: 'SET_BOOTING', v: false })
      }
    })()
    return () => { alive = false }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  /* ---- auth ---- */
  const login = useCallback(async (email: string, password: string) => {
    const { accessToken, refreshToken } = await authApi.login(email.trim(), password)
    tokenStore.set(accessToken, refreshToken)
    bridgeRef.current = null // rebuild the category bridge for the new user
    await loadAll()
    dispatch({ type: 'SET_AUTHED', v: true })
    navigate('/overview')
  }, [loadAll, navigate])

  const logout = useCallback(() => {
    authApi.logout().catch(() => { /* best-effort revoke */ })
    tokenStore.clear()
    bridgeRef.current = null
    budgetIdByCatRef.current = {}
    dispatch({ type: 'RESET' })
    navigate('/login')
  }, [navigate])

  /* ---- transactions ---- */
  const addTx = useCallback((t: Transaction) => {
    dispatch({ type: 'ADD_TX', tx: t })
    showToast('Transaction added', 'check_circle')
    ;(async () => {
      try {
        const bridge = await ensureBridge()
        const transactionType = t.amount >= 0 ? 'income' : 'expense'
        const categoryId = bridge.idForKey(t.cat)
        if (!categoryId) throw new Error('No matching category on the server')
        await txApi.create({
          accountId: t.acct,
          categoryId,
          title: clampLabel(t.merchant),
          shopName: clampLabel(t.merchant),
          amount: Math.abs(t.amount),
          transactionType,
          note: t.note || undefined,
          date: new Date(`${t.date}T${t.time || '12:00'}:00`).toISOString(),
        })
        await syncWrite()
      } catch (e) {
        showToast(e instanceof Error ? e.message : 'Could not save transaction', 'error')
        await syncWrite() // drop the optimistic row
      }
    })()
  }, [ensureBridge, syncWrite, showToast])

  const deleteTx = useCallback((id: string) => {
    dispatch({ type: 'DELETE_TX', id })
    showToast('Transaction deleted', 'delete')
    ;(async () => {
      try {
        await txApi.remove(id)
        await syncWrite()
      } catch (e) {
        showToast(e instanceof Error ? e.message : 'Could not delete transaction', 'error')
        await syncWrite() // restore the row
      }
    })()
  }, [syncWrite, showToast])

  /* ---- goals ---- */
  const addGoal = useCallback((g: SavingsGoal) => {
    dispatch({ type: 'ADD_GOAL', goal: g })
    showToast('Goal created', 'savings')
    ;(async () => {
      try {
        await goalApi.create({ goalName: clampLabel(g.name), targetAmount: g.target, priority: 'medium' })
        await syncWrite()
      } catch (e) {
        showToast(e instanceof Error ? e.message : 'Could not create goal', 'error')
        await syncWrite()
      }
    })()
  }, [syncWrite, showToast])

  const addGoalFunds = useCallback((id: string, amt: number) => {
    const funder = state.accounts.find(a => a.balance >= amt) ?? state.accounts[0]
    if (!funder) {
      showToast('Link an account first', 'error')
      return
    }
    dispatch({ type: 'ADD_GOAL_FUNDS', id, amt })
    showToast('Funds added', 'check_circle')
    ;(async () => {
      try {
        await goalApi.addFunds(id, { accountId: funder.id, amount: amt })
        await syncWrite()
      } catch (e) {
        showToast(e instanceof Error ? e.message : 'Could not add funds', 'error')
        await syncWrite()
      }
    })()
  }, [state.accounts, syncWrite, showToast])

  /* ---- budgets ---- */
  const setBudgetLimit = useCallback((cat: CategoryKey, limit: number) => {
    dispatch({ type: 'SET_BUDGET_LIMIT', cat, limit })
    showToast('Budget updated', 'check_circle')
    ;(async () => {
      try {
        const existingId = budgetIdByCatRef.current[cat]
        if (existingId) {
          await budgetApi.update(existingId, { amount: limit })
        } else {
          const bridge = await ensureBridge()
          const categoryId = bridge.idForKey(cat)
          if (!categoryId) throw new Error('No matching category on the server')
          await budgetApi.create({ categoryId, amount: limit, interval: 'monthly' })
        }
        await syncWrite()
      } catch (e) {
        showToast(e instanceof Error ? e.message : 'Could not update budget', 'error')
        await syncWrite()
      }
    })()
  }, [ensureBridge, syncWrite, showToast])

  /* ---- accounts ---- */
  const linkAccount = useCallback((bank: string) => {
    ;(async () => {
      try {
        const accountName = bank.length >= 4 ? bank : `${bank} Account`
        await accountApi.create({ accountName, accountType: 'wallet', balance: 0, currency: 'EGP' })
        await syncWrite()
        showToast(`${bank} connected`, 'check_circle')
      } catch (e) {
        showToast(e instanceof Error ? e.message : 'Could not link account', 'error')
      }
    })()
  }, [syncWrite, showToast])

  const value: AppStoreValue = {
    ...state,
    login,
    logout,
    refresh,
    addTx,
    deleteTx,
    addGoal,
    addGoalFunds,
    setBudgetLimit,
    linkAccount,
    setOpenTx: (t) => dispatch({ type: 'SET_OPEN_TX', tx: t }),
    setAddOpen: (v) => dispatch({ type: 'SET_ADD_OPEN', v }),
    setNewGoalOpen: (v) => dispatch({ type: 'SET_NEW_GOAL_OPEN', v }),
    setEditBudgetCat: (c) => dispatch({ type: 'SET_EDIT_BUDGET_CAT', cat: c }),
    setLinkOpen: (v) => dispatch({ type: 'SET_LINK_OPEN', v }),
    showToast,
    clearToast: () => dispatch({ type: 'CLEAR_TOAST' }),
    ramp,
    dark,
    accent,
  }

  return <AppCtx.Provider value={value}>{children}</AppCtx.Provider>
}

export function useOF(): AppStoreValue {
  const ctx = useContext(AppCtx)
  if (!ctx) throw new Error('useOF must be inside AppStore')
  return ctx
}
