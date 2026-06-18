/* ============================================================
 * CONTRACT (planning artifact) — OpenFin Web UI app store + routing surface
 * Becomes: src/store/AppStore.tsx (Context) + src/store/ThemeProvider.tsx
 * Mirrors the prototype's OFContext / useOF, split into domain vs theme.
 * ============================================================ */

import type {
  Transaction, Budget, SavingsGoal, Account,
  AccentKey, ThemeMode, CategoryKey,
} from './types.contract';

/* ---- toast payload ---- */
export interface ToastPayload {
  msg: string;
  icon?: string;                // Material Symbols name; defaults to 'check_circle'
}

/* ---- per-category ramp (accent-derived colors) ---- */
export type Ramp = Record<CategoryKey, string>;

/* ============================================================
 * AppStore — in-session domain + UI/overlay state + actions
 * Provided by <AppStore>, consumed via useOF().
 * NOTE: nothing here persists; resets on reload (FR-039).
 * ============================================================ */
export interface AppStoreValue {
  /* --- domain state (mutable in session) --- */
  tx: Transaction[];            // newest first
  budgets: Budget[];
  goals: SavingsGoal[];
  accounts: Account[];          // not mutated in this build

  /* --- mock auth gate (US9) --- */
  authed: boolean;
  login: () => void;            // accepts any input; sets authed, navigates to /overview
  logout: () => void;           // clears authed, navigates to /login

  /* --- overlay / UI state --- */
  openTx: Transaction | null;   // tx-detail drawer subject
  setOpenTx: (t: Transaction | null) => void;
  addOpen: boolean;
  setAddOpen: (v: boolean) => void;
  newGoalOpen: boolean;
  setNewGoalOpen: (v: boolean) => void;
  editBudgetCat: CategoryKey | null;
  setEditBudgetCat: (c: CategoryKey | null) => void;
  linkOpen: boolean;
  setLinkOpen: (v: boolean) => void;

  /* --- actions (each updates state immediately + toasts where noted) --- */
  addTx: (t: Transaction) => void;                 // prepend (newest first), close wizard, toast
  deleteTx: (id: string) => void;                  // remove, close drawer, toast (irreversible)
  addGoal: (g: SavingsGoal) => void;               // append, close modal, toast
  addGoalFunds: (id: string, amt: number) => void; // saved += amt (clamped to target), toast
  setBudgetLimit: (cat: CategoryKey, limit: number) => void; // update limit, close modal, toast
  toast: (msg: string, icon?: string) => void;     // transient feedback (FR-036)

  /* --- accent-derived ramp + active theme (read-only mirror for charts) --- */
  ramp: Ramp;
  dark: boolean;
  accent: AccentKey;
}

/* useOF(): typed consumer of AppStoreValue */
export type UseOF = () => AppStoreValue;

/* ============================================================
 * ThemeProvider — the only persisted slice (localStorage)
 * Kept separate so re-theming does not churn domain consumers.
 * ============================================================ */
export interface ThemeValue {
  theme: ThemeMode;             // persisted (FR-031)
  setDark: (dark: boolean) => void;
  accent: AccentKey;            // persisted (FR-032)
  setAccent: (a: AccentKey) => void;
  /* applies accentVars(accent, dark) as inline CSS vars on the root element,
     and toggles the `.dark` class — drives the live recolor (SC-003). */
}

/* ============================================================
 * Routing surface (React Router v7)
 * ============================================================ */
export const ROUTES = {
  login: '/login',              // public, entry point (FR-040)
  signup: '/signup',            // public
  overview: '/overview',        // protected default
  activity: '/activity',
  analytics: '/analytics',
  budgets: '/budgets',
  askFin: '/ask-fin',
  accounts: '/accounts',
  settings: '/settings',
} as const;

export type RoutePath = (typeof ROUTES)[keyof typeof ROUTES];

/* Sidebar / bottom-nav model (from web-dashboard.jsx NAV_MAIN / NAV_SECONDARY).
   `primary` items appear in the mobile bottom nav (FR-043). */
export interface NavItem {
  to: RoutePath;
  icon: string;                 // Material Symbols name
  label: string;
  badge?: boolean;              // attention dot (Ask Fin)
  primary: boolean;             // shown in mobile bottom nav
}

/* ============================================================
 * Global search (functional — FR-042 / SC-011)
 * ============================================================ */
export interface SearchResult {
  kind: 'transaction' | 'account';
  id: string;
  title: string;                // merchant / bank label
  subtitle: string;             // category·account / type
  /* select(): transaction -> open TxDetailDrawer; account -> navigate(ROUTES.accounts) */
}
export type SearchFn = (query: string) => SearchResult[];
