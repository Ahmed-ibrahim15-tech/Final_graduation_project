/**
 * Maps backend documents <-> the frontend's UI shapes.
 *
 * The UI is built around a fixed taxonomy of 9 category *keys* (groceries,
 * dining, …) with client-side icons/colors, while the backend stores named
 * categories referenced by ObjectId. We bridge the two by category name, and
 * sign-encode amounts (income +, expense −) for the UI.
 */
import type {
  Account, Transaction, Budget, SavingsGoal, CategoryKey, AccountType, User,
} from '../types'

/* ---- backend document shapes (only the fields we consume) ---- */
export interface BCategory {
  _id: string
  categoryName: string
  categoryType: 'income' | 'expense'
  isDefault?: boolean
}
export interface BAccount {
  _id: string
  accountName: string
  accountType: string
  balance: number
  currency: string
  icon?: string
  color?: string
}
export interface BRef {
  _id: string
  accountName?: string
  categoryName?: string
}
export interface BTransaction {
  _id: string
  accountId: BRef | string
  categoryId: BRef | string
  amount: number
  transactionType: 'income' | 'expense' | 'transfer'
  title: string
  shopName?: string
  note?: string
  date: string
}
export interface BBudget {
  _id: string
  categoryId: BRef | string
  amount: number
  spent: number
  interval: string
}
export interface BGoal {
  _id: string
  goalName: string
  targetAmount: number
  currentAmount: number
  priority?: string
  isCompleted?: boolean
}
export interface BUser {
  _id: string
  userName: string
  email: string
  createdAt?: string
}

const pad = (n: number) => String(n).padStart(2, '0')
const refId = (r: BRef | string) => (typeof r === 'string' ? r : r._id)

/* ---- category name <-> frontend key ---- */
// Backend default categories: Food, Transport, Shopping, Bills, Health,
// Entertainment (expense) + Salary, Freelance, Investment, Gift (income).
const NAME_TO_KEY: Record<string, CategoryKey> = {
  food: 'groceries',
  transport: 'transport',
  shopping: 'shopping',
  bills: 'bills',
  health: 'health',
  entertainment: 'fun',
  salary: 'income',
  freelance: 'income',
  investment: 'income',
  gift: 'income',
}

export function keyForCategoryName(name: string, type: 'income' | 'expense'): CategoryKey {
  return NAME_TO_KEY[name.trim().toLowerCase()] ?? (type === 'income' ? 'income' : 'shopping')
}

// Preferred backend category NAME to target when the UI creates something for a key.
const KEY_TO_NAME: Record<CategoryKey, string> = {
  income: 'Salary',
  groceries: 'Food',
  dining: 'Food',
  transport: 'Transport',
  shopping: 'Shopping',
  bills: 'Bills',
  health: 'Health',
  fun: 'Entertainment',
  transfer: 'Shopping', // no transfer category exists; bucket under Shopping on create
}

export interface CategoryBridge {
  byId: Record<string, { key: CategoryKey; name: string; type: 'income' | 'expense' }>
  /** resolve a frontend category key to a backend categoryId for create/update */
  idForKey: (key: CategoryKey) => string | undefined
}

export function buildCategoryBridge(cats: BCategory[]): CategoryBridge {
  const byId: CategoryBridge['byId'] = {}
  const byName: Record<string, BCategory> = {}
  for (const c of cats) {
    byId[c._id] = { key: keyForCategoryName(c.categoryName, c.categoryType), name: c.categoryName, type: c.categoryType }
    byName[c.categoryName.trim().toLowerCase()] = c
  }
  const idForKey = (key: CategoryKey) => {
    const hit = byName[KEY_TO_NAME[key].toLowerCase()]
    if (hit) return hit._id
    const wantType = key === 'income' ? 'income' : 'expense'
    return cats.find(c => c.categoryType === wantType)?._id
  }
  return { byId, idForKey }
}

/* ---- accounts ---- */
const ACCT_GRADIENTS: [string, string][] = [
  ['#1E3A8A', '#1565C0'],
  ['#14532D', '#15803D'],
  ['#7F1D1D', '#B91C1C'],
  ['#5B21B6', '#7C3AED'],
  ['#155E63', '#0E7490'],
  ['#7F1D1D', '#DC2626'],
]

function acctTypeToFront(t: string): AccountType {
  switch (t) {
    case 'wallet': return 'Wallet'
    case 'saving':
    case 'investment': return 'Savings'
    case 'credit':
    case 'loan': return 'Credit card'
    default: return 'Debit card' // checking
  }
}

export function mapAccount(a: BAccount, i: number): Account {
  const grad = ACCT_GRADIENTS[i % ACCT_GRADIENTS.length]
  // Trim type-ish words to get a short "bank" label.
  const bank =
    a.accountName.replace(/\b(account|current|credit\s*card|card|wallet|savings?|checking)\b/gi, '').trim() ||
    a.accountName
  return {
    id: a._id,
    bank,
    label: a.accountName,
    last4: a._id.slice(-4),
    type: acctTypeToFront(a.accountType),
    color: a.color || grad[1],
    gradient: grad,
    sender: (a.accountName.split(/\s+/)[0] || 'BANK').toUpperCase(),
    balance: a.balance,
  }
}

/* ---- transactions ---- */
export function mapTransaction(t: BTransaction, bridge: CategoryBridge): Transaction {
  let key: CategoryKey
  if (t.transactionType === 'income') key = 'income'
  else if (t.transactionType === 'transfer') key = 'transfer'
  else key = bridge.byId[refId(t.categoryId)]?.key ?? 'shopping'

  const d = new Date(t.date)
  const valid = !Number.isNaN(d.getTime())
  const date = valid ? `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}` : String(t.date).slice(0, 10)
  const time = valid ? `${pad(d.getHours())}:${pad(d.getMinutes())}` : ''
  const amount = t.transactionType === 'income' ? Math.abs(t.amount) : -Math.abs(t.amount)

  return {
    id: t._id,
    cat: key,
    merchant: t.shopName?.trim() || t.title || 'Transaction',
    note: t.note || '',
    amount,
    acct: refId(t.accountId),
    date,
    time,
    sms: '',
  }
}

/* ---- budgets ---- */
export function mapBudget(b: BBudget, bridge: CategoryBridge): Budget {
  const id = refId(b.categoryId)
  const name = typeof b.categoryId === 'string' ? undefined : b.categoryId.categoryName
  const key = bridge.byId[id]?.key ?? (name ? keyForCategoryName(name, 'expense') : 'shopping')
  return { cat: key, limit: b.amount, spent: b.spent }
}

/* ---- goals ---- */
const GOAL_ICON_POOL = [
  'savings', 'beach_access', 'laptop_mac', 'flight', 'home',
  'directions_car', 'school', 'fitness_center', 'favorite', 'camera_alt',
]

export function mapGoal(g: BGoal, i: number): SavingsGoal {
  return {
    id: g._id,
    name: g.goalName,
    icon: GOAL_ICON_POOL[i % GOAL_ICON_POOL.length],
    target: g.targetAmount,
    saved: g.currentAmount,
    color: 'primary',
  }
}

/* ---- user ---- */
export const PLACEHOLDER_USER: User = {
  name: 'OpenFin User',
  first: 'there',
  email: '',
  initials: 'OF',
  joined: '',
}

export function mapUser(u: BUser): User {
  const name = (u.userName || u.email || 'OpenFin User').trim()
  const parts = name.split(/\s+/).filter(Boolean)
  const initials = (parts.length >= 2 ? parts[0][0] + parts[1][0] : name.slice(0, 2)).toUpperCase()
  return {
    name,
    first: parts[0] || name,
    email: u.email,
    initials,
    joined: u.createdAt ? `Member since ${new Date(u.createdAt).getFullYear()}` : 'Member',
  }
}

/** Backend title/shopName must be 4–25 chars; clamp/pad a UI merchant string. */
export function clampLabel(raw: string): string {
  const base = (raw || '').trim() || 'Transaction'
  const padded = base.length >= 4 ? base : `${base} payment`
  return padded.slice(0, 25)
}
