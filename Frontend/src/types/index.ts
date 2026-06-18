/* ---- keyed enums ---- */
export type CategoryKey =
  | 'income'
  | 'groceries'
  | 'dining'
  | 'transport'
  | 'shopping'
  | 'bills'
  | 'health'
  | 'fun'
  | 'transfer'

export type AccountType = 'Credit card' | 'Debit card' | 'Savings' | 'Wallet'

export type AccentKey = 'green' | 'blue' | 'violet' | 'copper'
export type ThemeMode = 'light' | 'dark'

/* ---- entities ---- */
export interface User {
  name: string
  first: string
  email: string
  initials: string
  joined: string
}

export interface Category {
  label: string
  icon: string
  tone: 'primary' | 'pop' | 'tertiary' | 'secondary' | 'error'
}
export type CategoryMap = Record<CategoryKey, Category>

export interface Account {
  id: string
  bank: string
  label: string
  last4: string
  type: AccountType
  color: string
  gradient: [string, string]
  sender: string
  balance: number
}

export interface Transaction {
  id: string
  cat: CategoryKey
  merchant: string
  note: string
  amount: number
  acct: string
  date: string
  time: string
  sms: string
}

export interface Budget {
  cat: CategoryKey
  limit: number
  spent: number
}

export interface SavingsGoal {
  id: string
  name: string
  icon: string
  target: number
  saved: number
  color?: string
}

export interface Insight {
  id: string
  kind: 'alert' | 'bill' | 'detect' | 'save'
  icon: string
  title: string
  body: string
  action: string
  tone: 'pop' | 'tertiary' | 'primary'
}

export interface TrendPoint {
  m: string
  spent: number
  income: number
}

export interface SpendByCat {
  cat: CategoryKey
  value: number
}

export interface AiSummary {
  headline: string
  body: string
}

/* ---- Ask Fin chat ---- */
export type ChatRole = 'ai' | 'user'
export interface ChatMessage {
  id: string
  role: ChatRole
  text: string
  chart?: 'cats'
  bullets?: string[]
  note?: string
}
export interface ChatReply {
  text: string
  chart?: 'cats'
  bullets?: string[]
  note?: string
}
export type ChatIntent = 'money' | 'afford' | 'goal' | 'subs' | 'default'
export type ChatReplyMap = Record<ChatIntent, ChatReply>

/* ---- formatter contract ---- */
export interface EgpOptions {
  sign?: boolean
  dec?: boolean
}
export type FormatEGP = (n: number, opts?: EgpOptions) => string
