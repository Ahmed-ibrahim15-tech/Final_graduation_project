/**
 * OpenFin backend API client.
 *
 * Talks to the deployed Express backend (see VITE_API_URL). The backend wraps
 * every response in a `{ success, message, data }` envelope:
 *   success → { success: true,  message, data }
 *   error   → { success: false, message }
 *
 * Auth: protected calls send `authorization: bearer <accessToken>`. On a 401 the
 * client transparently refreshes via `POST /auth/refresh-token` (which reads the
 * raw refresh JWT as the authorization header and rotates both tokens), then
 * retries once. If refresh fails, tokens are cleared and an AuthExpiredError is
 * thrown so the store can route the user back to login.
 */

const BASE = (import.meta.env.VITE_API_URL ?? 'https://openfin-backend.vercel.app').replace(/\/+$/, '')

const ACCESS_KEY = 'of_access'
const REFRESH_KEY = 'of_refresh'

export const tokenStore = {
  get access(): string | null { return localStorage.getItem(ACCESS_KEY) },
  get refresh(): string | null { return localStorage.getItem(REFRESH_KEY) },
  set(access: string, refresh?: string) {
    localStorage.setItem(ACCESS_KEY, access)
    if (refresh) localStorage.setItem(REFRESH_KEY, refresh)
  },
  clear() {
    localStorage.removeItem(ACCESS_KEY)
    localStorage.removeItem(REFRESH_KEY)
  },
}

export class ApiError extends Error {
  status: number
  constructor(message: string, status: number) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

export class AuthExpiredError extends ApiError {
  constructor() {
    super('Your session expired — please sign in again.', 401)
    this.name = 'AuthExpiredError'
  }
}

interface Envelope<T> {
  success: boolean
  message: string
  data?: T
  /** Joi validation details (present on 400 "validation Error" responses) */
  errors?: { message: string; path?: (string | number)[] }[]
}

interface ReqOpts {
  method?: string
  body?: unknown
  /** include the bearer access token (default true) */
  auth?: boolean
  _retry?: boolean
}

async function send(path: string, opts: ReqOpts): Promise<Response> {
  const { method = 'GET', body, auth = true } = opts
  const headers: Record<string, string> = {}
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  if (auth) {
    const t = tokenStore.access
    if (t) headers['authorization'] = `bearer ${t}`
  }
  return fetch(`${BASE}${path}`, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  })
}

async function tryRefresh(): Promise<boolean> {
  const rt = tokenStore.refresh
  if (!rt) return false
  try {
    // refresh-token reads the raw header value as the refresh JWT (no prefix)
    const res = await fetch(`${BASE}/auth/refresh-token`, {
      method: 'POST',
      headers: { authorization: rt },
    })
    if (!res.ok) return false
    const json = (await res.json()) as Envelope<{ accessToken: string; refreshToken?: string }>
    if (json.success && json.data?.accessToken) {
      tokenStore.set(json.data.accessToken, json.data.refreshToken)
      return true
    }
  } catch {
    /* network error → treat as refresh failure */
  }
  return false
}

export async function api<T = unknown>(path: string, opts: ReqOpts = {}): Promise<T> {
  const res = await send(path, opts)

  let json: Envelope<T> | null = null
  try {
    json = (await res.json()) as Envelope<T>
  } catch {
    /* non-JSON body (shouldn't happen on this API) */
  }

  // Expired/invalid token → refresh once, then retry the original request.
  if (res.status === 401 && opts.auth !== false && !opts._retry) {
    const refreshed = await tryRefresh()
    if (refreshed) return api<T>(path, { ...opts, _retry: true })
    tokenStore.clear()
    throw new AuthExpiredError()
  }

  if (!res.ok || (json && json.success === false)) {
    // Prefer the first Joi detail over the generic "validation Error" message.
    const detail = json?.errors?.[0]?.message?.replace(/"/g, '')
    throw new ApiError(detail || json?.message || `Request failed (${res.status})`, res.status)
  }

  return (json?.data ?? ({} as T))
}

/* ------------------------------------------------------------------ *
 * Endpoint helpers — return the inner `data` payload already unwrapped.
 * ------------------------------------------------------------------ */
import type {
  BAccount, BCategory, BTransaction, BBudget, BGoal, BUser,
} from './mappers'

export interface Tokens { accessToken: string; refreshToken: string }

export const authApi = {
  login: (email: string, password: string) =>
    api<Tokens>('/auth/login', { method: 'POST', auth: false, body: { email, password } }),
  signup: (body: {
    userName: string; email: string; password: string; phone: string; currency?: string; language?: string
  }) => api<{ userId: string }>('/auth/signup', { method: 'POST', auth: false, body }),
  confirmEmail: (email: string, code: string) =>
    api<unknown>('/auth/confirm-email', { method: 'POST', auth: false, body: { email, code } }),
  logout: () => api<unknown>('/auth/logout', { method: 'POST' }),
}

export const accountApi = {
  list: () => api<{ accounts: BAccount[] }>('/account/accounts').then(d => d.accounts ?? []),
  create: (body: { accountName: string; accountType: string; balance?: number; currency?: string }) =>
    api<{ account: BAccount }>('/account/create-account', { method: 'POST', body }).then(d => d.account),
}

export const categoryApi = {
  list: (type: 'income' | 'expense') =>
    api<{ categories: BCategory[] }>(`/category/all-categories?categoryType=${type}`).then(d => d.categories ?? []),
}

export const txApi = {
  list: (size = 100) =>
    api<{ transactions: BTransaction[] }>(`/transaction/get-transactions?size=${size}`).then(d => d.transactions ?? []),
  create: (body: {
    accountId: string; categoryId: string; title: string; shopName: string
    amount: number; transactionType: string; note?: string; date: string
  }) => api<{ transaction: BTransaction }>('/transaction/create-transaction', { method: 'POST', body }).then(d => d.transaction),
  remove: (id: string) => api<unknown>(`/transaction/delete-transaction/${id}`, { method: 'DELETE' }),
}

export const budgetApi = {
  list: (size = 100) =>
    api<{ budgets: BBudget[] }>(`/budget/all-budgets?size=${size}`).then(d => d.budgets ?? []),
  create: (body: { categoryId: string; amount: number; interval: string }) =>
    api<{ budget: BBudget }>('/budget/create-budget', { method: 'POST', body }).then(d => d.budget),
  update: (id: string, body: { amount: number }) =>
    api<{ budget: BBudget }>(`/budget/update-budget/${id}`, { method: 'PATCH', body }).then(d => d.budget),
}

export const goalApi = {
  list: (size = 100) =>
    api<{ goals: BGoal[] }>(`/goal/all-goals?size=${size}`).then(d => d.goals ?? []),
  create: (body: { goalName: string; targetAmount: number; priority?: string }) =>
    api<{ goal: BGoal }>('/goal/create-goal', { method: 'POST', body }).then(d => d.goal),
  addFunds: (id: string, body: { accountId: string; amount: number }) =>
    api<unknown>(`/goal/add-funds/${id}`, { method: 'PATCH', body }),
}

export const userApi = {
  profile: () => api<{ user: BUser }>('/user/profile').then(d => d.user),
}

export interface AssistantTurn { role: 'user' | 'assistant'; content: string }

export const assistantApi = {
  // AskFin: the backend gathers the user's full financial snapshot and answers via Groq.
  ask: (question: string, history: AssistantTurn[] = []) =>
    api<{ reply: string }>('/assistant', { method: 'POST', body: { question, history } }).then(d => d.reply),
}
