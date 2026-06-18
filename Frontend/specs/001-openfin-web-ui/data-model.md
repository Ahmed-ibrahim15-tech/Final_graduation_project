# Phase 1 — Data Model: OpenFin Web UI

This is the **in-memory, mock** data model for the UI-only build. Field shapes are taken directly
from the handoff's `web/data.jsx` (the authoritative seed). Types are mirrored in
[`contracts/types.contract.ts`](./contracts/types.contract.ts), which becomes `src/types/index.ts`
and the seed for the future shared API contract (Constitution I & IV).

Conventions: `amount`/`balance` are **integers in EGP** (negative = outflow/liability). `cat` and
`acct` are foreign keys into `CATS` and `ACCOUNTS`. Dates are `YYYY-MM-DD` strings; times are
`HH:MM` strings. There is **no persistence**: editing/adding mutates React state only and resets on
reload, except `theme`/`accent` (localStorage).

---

## Entities

### User  (singleton — the signed-in account holder)
| Field | Type | Notes |
|-------|------|-------|
| `name` | string | "Yara Hassan" |
| `first` | string | "Yara" — used in the greeting (FR-005) |
| `email` | string | shown in sidebar + Settings |
| `initials` | string | "YH" — Avatar |
| `joined` | string | "Member since 2024" |

### Category  (`CATS`, keyed map)
| Field | Type | Notes |
|-------|------|-------|
| *key* | `CategoryKey` | `income \| groceries \| dining \| transport \| shopping \| bills \| health \| fun \| transfer` |
| `label` | string | display name |
| `icon` | string | Material Symbols name |
| `tone` | string | M3 tone role (`primary`/`pop`/`tertiary`/`secondary`/`error`) — informational; the live color comes from the accent **ramp**, see Derived Values |

### Account  (`ACCOUNTS[]`)
| Field | Type | Notes |
|-------|------|-------|
| `id` | string | `cib \| nbe \| misr \| vfc` (FK target for `tx.acct`) |
| `bank` | string | "CIB", "NBE", "Banque Misr", "Vodafone Cash" |
| `label` | string | display label ("CIB Credit") |
| `last4` | string | masked number suffix |
| `type` | `AccountType` | `Credit card \| Debit card \| Savings \| Wallet` |
| `color` | string (hex) | solid brand color (icon chips) |
| `gradient` | `[string, string]` | card header gradient |
| `sender` | string | SMS sender id the account is "linked via" |
| `balance` | number | EGP integer; **negative for credit/liabilities** |

### Transaction  (`TX[]`, newest-first)
| Field | Type | Notes |
|-------|------|-------|
| `id` | string | `t1…`; new ones `t<timestamp>` |
| `cat` | `CategoryKey` | FK → CATS |
| `merchant` | string | required to submit the wizard |
| `note` | string | optional free text |
| `amount` | number | EGP integer; **negative = expense, positive = income** |
| `acct` | string | FK → ACCOUNTS.id |
| `date` | string | `YYYY-MM-DD` |
| `time` | string | `HH:MM` |
| `sms` | string | the raw bank SMS it was "parsed" from (shown in the detail drawer) |

### Budget  (`BUDGETS[]`)
| Field | Type | Notes |
|-------|------|-------|
| `cat` | `CategoryKey` | FK → CATS |
| `limit` | number | monthly limit (editable, FR-025) |
| `spent` | number | spent this month (seed-static; **may exceed `limit`** → over state) |

### SavingsGoal  (`GOALS[]`)
| Field | Type | Notes |
|-------|------|-------|
| `id` | string | `g1…`; new ones `g<timestamp>` |
| `name` | string | required to create |
| `icon` | string | from `GOAL_ICONS` |
| `target` | number | positive target (required) |
| `saved` | number | progress; `addGoalFunds` adds, clamped to `target` |
| `color` | string | tone hint (informational; ring uses `--primary`) |

### Insight  (`INSIGHTS[]`) — the ambient "Fin" layer
| Field | Type | Notes |
|-------|------|-------|
| `id` | string | `i1…` |
| `kind` | string | `alert \| bill \| detect \| save` |
| `icon` | string | Material Symbols name |
| `title` | string | headline |
| `body` | string | supporting copy |
| `action` | string | CTA label |
| `tone` | string | `pop \| tertiary \| primary` |

### TrendPoint  (`TREND[]`, 6 months)
| Field | Type | Notes |
|-------|------|-------|
| `m` | string | month label ("Jan"…"Jun") |
| `spent` | number | month spend (latest month overridden to live `totalSpent`) |
| `income` | number | month income (dashed line) |

### SpendByCat  (`SPEND_BY_CAT[]`) — analytics donut seed
`{ cat: CategoryKey; value: number }`

### Chat  (`CHAT_SEED`, `CHAT_SUGGESTIONS`, `CHAT_REPLIES`)
- `ChatMessage`: `{ id: string; role: 'ai' | 'user'; text: string; chart?: 'cats'; bullets?: string[]; note?: string }`
- `CHAT_SUGGESTIONS`: `string[]` (4 prompt chips)
- `CHAT_REPLIES`: map keyed by intent (`money`/`afford`/`goal`/`subs`/`default`), each
  `{ text; chart?; bullets?; note? }` — selected by `matchReply()` keyword rules.

### AI Summary  (`AI_SUMMARY`)
`{ headline: string; body: string }` — Overview greeting subtitle.

### Preferences (UI state, partly persisted)
| Field | Type | Persist | Notes |
|-------|------|---------|-------|
| `theme` | `'light' \| 'dark'` | ✅ localStorage | FR-031 |
| `accent` | `'green' \| 'blue' \| 'violet' \| 'copper'` | ✅ localStorage | FR-032 |
| notification toggles (`bills`, `large`, `weekly`, `nudges`) | boolean | ❌ in-session | FR-033 |
| privacy toggles (`sms`, `biometric`) | boolean | ❌ in-session | FR-033 |
| `authed` | boolean | ❌ in-session | mock auth gate (US9) |

---

## Relationships

```
User (1) ───────────── (∞) Account ──── linked-via ──→ SMS sender
                              │
                              │ acct (FK)
                              ▼
        Category (1) ──cat── (∞) Transaction ──parsed-from──→ sms text
            │  ▲
       cat  │  │ cat
            ▼  │
         Budget │  (one per category, subset of categories)
                │
   SavingsGoal (independent of categories)
```

- `Transaction.acct` → `Account.id`; `Transaction.cat` → `CATS[key]`.
- `Budget.cat` → `CATS[key]` (budgets cover a subset: groceries, dining, transport, shopping, bills).
- Accounts are **not** mutated in this build (linking is demo-only); transactions, budgets, and
  goals are.

## Validation rules (enforced in the UI)

- **Add transaction** (FR-013): advance past amount step only when `parseFloat(amount) > 0`; final
  submit only when `merchant.trim()` is non-empty. Income forces `cat = 'income'`, stores a positive
  amount, and **skips the category step** (FR-011/012).
- **Edit budget** (FR-025): save only when `limit > 0`.
- **Create goal** (FR-027): save only when `name.trim()` non-empty **and** `target > 0`.
- **Add funds** (FR-026): `saved` clamped to `target`; when `saved >= target` the goal is "reached"
  and the add action is disabled.

## Derived values (computed in components, not stored)

| Value | Formula | Used by |
|-------|---------|---------|
| Net worth | `Σ account.balance` | Overview hero, Accounts |
| Assets / Liabilities | `Σ balance>0` / `Σ balance<0` | Accounts |
| Total spent (month) | `Σ budget.spent` | Overview, Analytics, Budgets |
| Total limit | `Σ budget.limit` | Overview, Budgets |
| Budget % used | `round(totalSpent/totalLimit*100)`; `>100` ⇒ over | Overview, Budgets ring |
| Per-category over? | `budget.spent > budget.limit` ⇒ negative color + "over by" | Overview, Budgets |
| Money in / out / net | `Σ amount>0` / `Σ amount<0` / sum over **filtered** tx | Activity |
| Donut data | `budgets.map → { cat, value: spent, color: ramp[cat] }` | Overview, Analytics |
| Trend (live) | `TREND` with last month's `spent` overridden to `totalSpent` | Overview, Analytics |
| Trend delta | `round((1 - totalSpent/prevSpent) * 100)` | Overview, Analytics |
| Days left in month | `daysInMonth - today.getDate()` | Overview "Spent" card |
| Goal % | `round(saved/target*100)` | Budgets, Overview goal rings |
| Category ramp | `buildRamp(dark)` → per-category `color-mix(--primary <step>%, neutral)` | all charts/icons |

> These aggregations are **presentation derivations** over the mock data, deliberately isolated so
> they can move behind the API in a later milestone (Constitution I).
