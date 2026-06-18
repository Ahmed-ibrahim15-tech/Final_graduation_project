import type {
  User, CategoryMap, Account, Transaction, Budget, SavingsGoal,
  Insight, TrendPoint, SpendByCat, AiSummary, ChatMessage, ChatReplyMap,
} from '../types'

export const USER: User = {
  name: 'Yara Hassan',
  first: 'Yara',
  email: 'yara.hassan@gmail.com',
  initials: 'YH',
  joined: 'Member since 2024',
}

export const CATS: CategoryMap = {
  income:    { label: 'Income',    icon: 'trending_up',     tone: 'primary' },
  groceries: { label: 'Groceries', icon: 'shopping_cart',   tone: 'pop' },
  dining:    { label: 'Dining',    icon: 'restaurant',      tone: 'tertiary' },
  transport: { label: 'Transport', icon: 'directions_car',  tone: 'secondary' },
  shopping:  { label: 'Shopping',  icon: 'shopping_bag',    tone: 'pop' },
  bills:     { label: 'Bills',     icon: 'receipt_long',    tone: 'secondary' },
  health:    { label: 'Health',    icon: 'favorite',        tone: 'error' },
  fun:       { label: 'Fun',       icon: 'celebration',     tone: 'tertiary' },
  transfer:  { label: 'Transfer',  icon: 'swap_horiz',      tone: 'primary' },
}

export const ACCOUNTS: Account[] = [
  {
    id: 'cib',
    bank: 'CIB',
    label: 'CIB Credit',
    last4: '4821',
    type: 'Credit card',
    color: '#1565C0',
    gradient: ['#1E3A8A', '#1565C0'],
    sender: 'CIB-BANK',
    balance: -12500,
  },
  {
    id: 'nbe',
    bank: 'NBE',
    label: 'NBE Savings',
    last4: '7390',
    type: 'Savings',
    color: '#15803D',
    gradient: ['#14532D', '#15803D'],
    sender: 'NBE-EGYPT',
    balance: 87400,
  },
  {
    id: 'misr',
    bank: 'Banque Misr',
    label: 'Misr Debit',
    last4: '1147',
    type: 'Debit card',
    color: '#B91C1C',
    gradient: ['#7F1D1D', '#B91C1C'],
    sender: 'BM-BANQUE',
    balance: 23150,
  },
  {
    id: 'vfc',
    bank: 'Vodafone Cash',
    label: 'VF Cash',
    last4: '0033',
    type: 'Wallet',
    color: '#DC2626',
    gradient: ['#7F1D1D', '#DC2626'],
    sender: 'VF-CASH',
    balance: 4200,
  },
]

export const TX: Transaction[] = [
  {
    id: 't1',
    cat: 'groceries',
    merchant: 'Carrefour Market',
    note: 'Weekly groceries',
    amount: -890,
    acct: 'cib',
    date: '2026-06-14',
    time: '11:23',
    sms: 'CIB: Debit E£890.00 at CARREFOUR on 14/06/2026 11:23. Avail Bal: E£11,610.00.',
  },
  {
    id: 't2',
    cat: 'dining',
    merchant: 'Koshary El Tahrir',
    note: 'Lunch with team',
    amount: -185,
    acct: 'cib',
    date: '2026-06-13',
    time: '13:45',
    sms: 'CIB: Debit E£185.00 at KOSHARY EL TAHRIR on 13/06/2026 13:45. Avail Bal: E£12,500.00.',
  },
  {
    id: 't3',
    cat: 'transport',
    merchant: 'Uber Egypt',
    note: 'Office commute',
    amount: -95,
    acct: 'vfc',
    date: '2026-06-13',
    time: '08:30',
    sms: 'VF-CASH: Payment E£95.00 to UBER on 13/06/2026 08:30. Balance: E£4,200.00.',
  },
  {
    id: 't4',
    cat: 'income',
    merchant: 'Tech Solutions SAE',
    note: 'June salary',
    amount: 28500,
    acct: 'nbe',
    date: '2026-06-10',
    time: '09:00',
    sms: 'NBE: Credit E£28,500.00 from TECH SOLUTIONS SAE on 10/06/2026 09:00. Bal: E£87,400.00.',
  },
  {
    id: 't5',
    cat: 'bills',
    merchant: 'WE Telecom',
    note: 'Internet & phone bill',
    amount: -450,
    acct: 'nbe',
    date: '2026-06-09',
    time: '10:15',
    sms: 'NBE: Debit E£450.00 to WE TELECOM on 09/06/2026 10:15. Bal: E£58,900.00.',
  },
  {
    id: 't6',
    cat: 'shopping',
    merchant: 'IKEA Egypt',
    note: 'New desk lamp',
    amount: -750,
    acct: 'cib',
    date: '2026-06-08',
    time: '16:20',
    sms: 'CIB: Debit E£750.00 at IKEA EGYPT on 08/06/2026 16:20. Avail Bal: E£13,000.00.',
  },
  {
    id: 't7',
    cat: 'health',
    merchant: 'Cairo Medical Center',
    note: 'Annual checkup',
    amount: -600,
    acct: 'cib',
    date: '2026-06-07',
    time: '11:00',
    sms: 'CIB: Debit E£600.00 at CAIRO MEDICAL on 07/06/2026 11:00. Avail Bal: E£13,750.00.',
  },
  {
    id: 't8',
    cat: 'groceries',
    merchant: 'Spinneys',
    note: '',
    amount: -1240,
    acct: 'misr',
    date: '2026-06-06',
    time: '18:55',
    sms: 'BM-BANQUE: Purchase E£1,240.00 at SPINNEYS on 06/06/2026 18:55. Balance: E£24,390.00.',
  },
  {
    id: 't9',
    cat: 'fun',
    merchant: 'Netflix',
    note: 'Monthly subscription',
    amount: -199,
    acct: 'cib',
    date: '2026-06-05',
    time: '00:01',
    sms: 'CIB: Debit E£199.00 to NETFLIX on 05/06/2026 00:01. Avail Bal: E£14,350.00.',
  },
  {
    id: 't10',
    cat: 'dining',
    merchant: 'Hardees Egypt',
    note: 'Family dinner',
    amount: -560,
    acct: 'cib',
    date: '2026-06-04',
    time: '20:30',
    sms: 'CIB: Debit E£560.00 at HARDEES on 04/06/2026 20:30. Avail Bal: E£14,549.00.',
  },
  {
    id: 't11',
    cat: 'transfer',
    merchant: 'Sara Hassan',
    note: 'Mom transfer',
    amount: -2000,
    acct: 'nbe',
    date: '2026-06-03',
    time: '14:00',
    sms: 'NBE: Transfer E£2,000.00 to SARA HASSAN on 03/06/2026 14:00. Bal: E£59,350.00.',
  },
  {
    id: 't12',
    cat: 'bills',
    merchant: 'EG Electric',
    note: 'Electricity bill',
    amount: -380,
    acct: 'nbe',
    date: '2026-06-02',
    time: '09:30',
    sms: 'NBE: Payment E£380.00 to EG ELECTRIC on 02/06/2026 09:30. Bal: E£61,350.00.',
  },
  {
    id: 't13',
    cat: 'transport',
    merchant: 'Cairo Metro',
    note: 'Monthly pass',
    amount: -220,
    acct: 'vfc',
    date: '2026-06-01',
    time: '07:45',
    sms: 'VF-CASH: Payment E£220.00 to CAIRO METRO on 01/06/2026 07:45. Balance: E£4,295.00.',
  },
  {
    id: 't14',
    cat: 'shopping',
    merchant: 'H&M Egypt',
    note: 'Summer clothes',
    amount: -980,
    acct: 'misr',
    date: '2026-05-30',
    time: '15:10',
    sms: 'BM-BANQUE: Purchase E£980.00 at H&M on 30/05/2026 15:10. Balance: E£25,630.00.',
  },
]

export const BUDGETS: Budget[] = [
  { cat: 'groceries', limit: 3000, spent: 2130 },
  { cat: 'dining',    limit: 1500, spent: 1745 },
  { cat: 'transport', limit: 800,  spent: 315 },
  { cat: 'shopping',  limit: 2000, spent: 1730 },
  { cat: 'bills',     limit: 1200, spent: 830 },
]

export const GOALS: SavingsGoal[] = [
  { id: 'g1', name: 'Emergency Fund',   icon: 'savings',       target: 50000, saved: 32000, color: 'primary' },
  { id: 'g2', name: 'Red Sea Vacation', icon: 'beach_access',  target: 15000, saved: 8500,  color: 'tertiary' },
  { id: 'g3', name: 'New Laptop',       icon: 'laptop_mac',    target: 25000, saved: 12000, color: 'pop' },
]

export const SPEND_BY_CAT: SpendByCat[] = [
  { cat: 'groceries', value: 2130 },
  { cat: 'dining',    value: 1745 },
  { cat: 'shopping',  value: 1730 },
  { cat: 'bills',     value: 830 },
  { cat: 'transport', value: 315 },
  { cat: 'health',    value: 600 },
  { cat: 'fun',       value: 199 },
  { cat: 'transfer',  value: 2000 },
]

export const TREND: TrendPoint[] = [
  { m: 'Jan', spent: 8400,  income: 28500 },
  { m: 'Feb', spent: 9100,  income: 28500 },
  { m: 'Mar', spent: 7800,  income: 29000 },
  { m: 'Apr', spent: 10200, income: 28500 },
  { m: 'May', spent: 9600,  income: 28500 },
  { m: 'Jun', spent: 7549,  income: 28500 },
]

export const INSIGHTS: Insight[] = [
  {
    id: 'i1',
    kind: 'alert',
    icon: 'warning',
    title: 'Dining over budget',
    body: 'You\'ve spent E£ 1,745 of your E£ 1,500 dining limit this month.',
    action: 'View budgets',
    tone: 'pop',
  },
  {
    id: 'i2',
    kind: 'bill',
    icon: 'receipt_long',
    title: 'Bills due soon',
    body: 'Netflix renews on Jun 5 · E£ 199',
    action: 'View activity',
    tone: 'tertiary',
  },
  {
    id: 'i3',
    kind: 'save',
    icon: 'savings',
    title: 'Great savings pace',
    body: 'You\'re on track to hit your Emergency Fund goal by November.',
    action: 'View goals',
    tone: 'primary',
  },
  {
    id: 'i4',
    kind: 'detect',
    icon: 'search',
    title: 'Possible duplicate',
    body: '2 Uber charges in the same hour on Jun 13 — check activity.',
    action: 'View activity',
    tone: 'tertiary',
  },
]

export const AI_SUMMARY: AiSummary = {
  headline: 'You\'re 22% under last month\'s spend — nice restraint.',
  body: 'Dining is the only category over budget. Groceries and shopping are on pace.',
}

export const CHAT_SEED: ChatMessage[] = [
  {
    id: 'ai-0',
    role: 'ai',
    text: 'Hi 👋 I\'m Fin. I can see your accounts, budgets, goals and transactions — ask me anything about your money.',
  },
]

export const CHAT_SUGGESTIONS: string[] = [
  'Where did my money go this month?',
  'Can I afford a vacation?',
  'How can I hit my savings goal faster?',
  'Find my subscriptions',
]

export const CHAT_REPLIES: ChatReplyMap = {
  money: {
    text: 'This month you\'ve spent E£ 7,549 across 8 categories. Here\'s the breakdown:',
    chart: 'cats',
    note: 'Dining (E£ 1,745) is over your E£ 1,500 limit. Consider meal prepping to cut back.',
  },
  afford: {
    text: 'Let\'s see — your Red Sea Vacation goal needs E£ 6,500 more. At your current savings rate of about E£ 2,000/month you\'d be ready by September.',
    bullets: [
      'Current savings pace: ~E£ 2,000 / month',
      'Remaining to goal: E£ 6,500',
      'Estimated ready: September 2026',
      'Tip: redirect your dining overage to accelerate by ~3 weeks',
    ],
  },
  goal: {
    text: 'To hit your Emergency Fund goal of E£ 50,000 by November, you need to save about E£ 3,600/month for 5 months.',
    bullets: [
      'Goal: E£ 50,000 — already saved E£ 32,000',
      'Remaining: E£ 18,000 over 5 months',
      'Required monthly save: E£ 3,600',
      'Your current surplus: ~E£ 2,400/month',
    ],
    note: 'You\'re E£ 1,200/month short. Trimming dining + shopping to budget would cover the gap.',
  },
  subs: {
    text: 'I found 1 active subscription from your transaction history:',
    bullets: ['Netflix — E£ 199/month (Jun 5)'],
    note: 'That\'s E£ 199/month or ~E£ 2,388/year. Check if you\'re still using it!',
  },
  default: {
    text: 'Great question! Based on your June spending so far you\'re doing well overall. Dining is your only over-budget category. Want me to break down any specific area?',
  },
}

/* ---- Linkable banks (Link Account modal) ---- */
export const LINKABLE = [
  { id: 'cib2',    bank: 'CIB',           icon: '🏦' },
  { id: 'nbe2',    bank: 'NBE',           icon: '🏛️' },
  { id: 'misr2',   bank: 'Banque Misr',   icon: '🕌' },
  { id: 'alex',    bank: 'Bank of Alex',  icon: '🏛️' },
  { id: 'qnb',     bank: 'QNB Egypt',     icon: '🏦' },
  { id: 'hsbc',    bank: 'HSBC Egypt',    icon: '🌐' },
  { id: 'vfc2',    bank: 'Vodafone Cash', icon: '📱' },
  { id: 'ets',     bank: 'EtisalatCash',  icon: '📱' },
]

export const GOAL_ICONS = [
  'savings', 'beach_access', 'laptop_mac', 'directions_car', 'home',
  'flight', 'school', 'favorite', 'cake', 'child_care',
  'fitness_center', 'camera_alt', 'headphones', 'restaurant', 'local_hospital',
]
