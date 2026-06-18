/* ============================================================
 * CONTRACT (planning artifact) — OpenFin Web UI entity + data-module types
 * Becomes: src/types/index.ts
 * Source of truth for shapes: handoff web/data.jsx
 * These mirror future API resource shapes (Constitution I & IV).
 * ============================================================ */

/* ---- keyed enums ---- */
export type CategoryKey =
  | 'income' | 'groceries' | 'dining' | 'transport'
  | 'shopping' | 'bills' | 'health' | 'fun' | 'transfer';

export type AccountType = 'Credit card' | 'Debit card' | 'Savings' | 'Wallet';

export type AccentKey = 'green' | 'blue' | 'violet' | 'copper';
export type ThemeMode = 'light' | 'dark';

/* ---- entities ---- */
export interface User {
  name: string;
  first: string;
  email: string;
  initials: string;
  joined: string;
}

export interface Category {
  label: string;
  icon: string;                 // Material Symbols name
  tone: 'primary' | 'pop' | 'tertiary' | 'secondary' | 'error';
}
export type CategoryMap = Record<CategoryKey, Category>;

export interface Account {
  id: string;                   // 'cib' | 'nbe' | 'misr' | 'vfc'
  bank: string;
  label: string;
  last4: string;
  type: AccountType;
  color: string;                // hex
  gradient: [string, string];   // card header gradient stops
  sender: string;               // SMS sender id
  balance: number;              // EGP integer; negative = liability
}

export interface Transaction {
  id: string;
  cat: CategoryKey;
  merchant: string;
  note: string;
  amount: number;               // EGP integer; negative = expense, positive = income
  acct: string;                 // Account.id
  date: string;                 // YYYY-MM-DD
  time: string;                 // HH:MM
  sms: string;                  // raw bank SMS the tx was "parsed" from
}

export interface Budget {
  cat: CategoryKey;
  limit: number;                // editable
  spent: number;                // may exceed limit (over state)
}

export interface SavingsGoal {
  id: string;
  name: string;
  icon: string;
  target: number;               // > 0
  saved: number;                // clamped to target on add-funds
  color?: string;               // tone hint (informational)
}

export interface Insight {
  id: string;
  kind: 'alert' | 'bill' | 'detect' | 'save';
  icon: string;
  title: string;
  body: string;
  action: string;
  tone: 'pop' | 'tertiary' | 'primary';
}

export interface TrendPoint {
  m: string;                    // month label
  spent: number;
  income: number;
}

export interface SpendByCat {
  cat: CategoryKey;
  value: number;
}

export interface AiSummary {
  headline: string;
  body: string;
}

/* ---- Ask Fin chat ---- */
export type ChatRole = 'ai' | 'user';
export interface ChatMessage {
  id: string;
  role: ChatRole;
  text: string;
  chart?: 'cats';               // inline CatBars
  bullets?: string[];
  note?: string;
}
export interface ChatReply {
  text: string;
  chart?: 'cats';
  bullets?: string[];
  note?: string;
}
export type ChatIntent = 'money' | 'afford' | 'goal' | 'subs' | 'default';
export type ChatReplyMap = Record<ChatIntent, ChatReply>;

/* ---- the mock data module shape (the future-API seam) ---- */
export interface OpenFinData {
  USER: User;
  CATS: CategoryMap;
  ACCOUNTS: Account[];
  TX: Transaction[];            // newest first
  BUDGETS: Budget[];
  GOALS: SavingsGoal[];
  SPEND_BY_CAT: SpendByCat[];
  TREND: TrendPoint[];
  INSIGHTS: Insight[];
  AI_SUMMARY: AiSummary;
  CHAT_SEED: ChatMessage[];
  CHAT_SUGGESTIONS: string[];
  CHAT_REPLIES: ChatReplyMap;
}

/* ---- formatter contract (port of EGP()) ---- */
export interface EgpOptions { sign?: boolean; dec?: boolean }
export type FormatEGP = (n: number, opts?: EgpOptions) => string;
