# Feature Specification: OpenFin Web — Personal Finance Dashboard (UI)

**Feature Branch**: `001-openfin-web-ui`

**Created**: 2026-06-14

**Status**: Draft

**Input**: User description: "Fetch this design file, read its readme, and implement the relevant aspects of the design. Implement: web/OpenFin Web.html. We are just implementing the UI for now everything is mock data"

## Overview

OpenFin is a personal-finance product for the Egyptian market that automatically tracks spending by reading bank/card SMS messages and layers an AI assistant ("Fin"), insights, budgets, analytics, and savings goals on top. This feature delivers the **desktop web application** — the dashboard a user logs into to see their whole financial picture in one place.

This specification covers the **web UI only**, built against **mock data**. There is no real backend, authentication, SMS ingestion, or persistence in this scope; every figure and interaction is demonstrated with seeded sample data. The goal is a faithful, polished recreation of the handoff design at `web/OpenFin Web.html`.

## Clarifications

### Session 2026-06-14

- Q: How should primary navigation adapt on small / mobile-width viewports? → A: On mobile widths the sidebar is replaced by a fixed bottom navigation bar (mirroring the mobile app); the full sidebar is used at desktop widths.
- Q: Is authentication in scope for this UI build, given the design bundle has no web auth screens? → A: Yes — include mock login and sign-up screens (no real authentication) that route into the dashboard.
- Q: Should user preferences persist across reloads, or reset each session? → A: Theme and accent persist via local browser storage; all other state (transactions, budgets, goals, toggles, auth/session) stays in-session.
- Q: Should the topbar search and notifications be functional or presentational? → A: Global search is functional (surfaces and opens matching transactions/accounts); the notifications control stays presentational.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - See my whole financial picture at a glance (Priority: P1)

A returning user opens OpenFin and lands on the **Overview** dashboard. Without any action, they see a personalized greeting, an AI summary of how their month is going, and a bento-grid of cards: their **net worth**, how much they've **spent this month** versus their budget, whether they're **on track to save**, a **6-month spending trend**, spending **by category**, their **connected accounts**, **recent transactions**, a **Fin** assistant panel, **category budgets**, and **savings goals**. Headline numbers animate up on load and charts draw themselves in.

**Why this priority**: The Overview is the product itself — the surface the user "logs into." It delivers value on its own and is the entry point every other journey branches from.

**Independent Test**: Load the app and confirm the Overview renders all cards with correctly formatted EGP figures, the greeting and AI summary, an animated net-worth hero, and working "see all / manage" links that navigate to the corresponding sections.

**Acceptance Scenarios**:

1. **Given** the app has loaded, **When** the Overview appears, **Then** the user sees their net worth, amount spent vs. monthly budget (with percent used, amount left, and days remaining), projected savings progress, a spending-trend chart, a by-category donut, connected accounts, recent transactions, a Fin panel, category budgets, and savings goals.
2. **Given** the Overview is displayed, **When** a category is over its budget (e.g. Dining), **Then** that budget row is visually flagged (red bar and "over" label).
3. **Given** the Overview is displayed, **When** the user clicks a card's action link (e.g. "See all", "Analytics", "Manage budgets", "All accounts"), **Then** the app navigates to the matching section.
4. **Given** the Overview is displayed, **When** the user changes the Week/Month/Year period control, **Then** the control reflects the selected period.

---

### User Story 2 - Add a transaction quickly (Priority: P1)

A user records a new expense or income through a guided **3-step wizard**: (1) choose Expense or Income and enter the amount (with quick-amount chips and Enter-to-advance), (2) pick a category from a visual grid (skipped for income), (3) enter the merchant/source, choose the paying/receiving account, set the date, and add an optional note — with a live preview of how the transaction will appear. On confirmation, the transaction is added and the user sees a confirmation toast, and balances, budgets, and the category donut update immediately.

**Why this priority**: Adding transactions is the core write action of the product and the flow the user iterated on most. It is reachable from every screen (topbar "Add transaction" button) and from Activity.

**Independent Test**: Open the Add-transaction wizard from the topbar, complete all steps for an expense and for income, confirm the new entry appears at the top of Recent transactions / Activity, and confirm a success toast is shown.

**Acceptance Scenarios**:

1. **Given** the wizard is open on step 1, **When** the user enters an amount and continues, **Then** they advance to the category step (expense) or directly to details (income).
2. **Given** the amount is empty or zero, **When** the user attempts to continue, **Then** the Continue action is disabled.
3. **Given** the user is on step 3, **When** the merchant/source is empty, **Then** the final "Add transaction" action is disabled.
4. **Given** a completed wizard, **When** the user confirms, **Then** the wizard closes, a "Transaction added" toast appears, the new transaction shows at the top of the recent/activity lists, and dependent figures (spent total, donut, account-derived totals) reflect the change.
5. **Given** a partially completed wizard, **When** the user clicks a completed progress segment or "Back", **Then** they return to that earlier step with their prior choices intact, summarized as recap pills.

---

### User Story 3 - Review and search my transaction history (Priority: P2)

A user opens **Activity** to browse all transactions. They see money-in / money-out / net summary stats for the current view, then a list grouped by date (with relative labels like "Today"/"Yesterday" and a per-day total). They can search by merchant/note and filter by category and by account. Selecting any transaction opens a **detail drawer** showing the full breakdown, including the original bank SMS the transaction was "parsed" from, with Split / Recategorize / Delete actions. An empty state appears when filters match nothing.

**Why this priority**: Browsing history and inspecting the SMS-parsed detail is the product's signature trust-building feature, but it builds on the data shown in the Overview.

**Independent Test**: Open Activity, apply a search term and category/account filters, confirm the list narrows and the summary stats and count update; open a transaction and confirm the drawer shows its details and parsed SMS; clear filters to an impossible combination and confirm the empty state.

**Acceptance Scenarios**:

1. **Given** Activity is open, **When** the user types a search term, **Then** only transactions whose merchant or note matches remain, and the header count shows "filtered".
2. **Given** Activity is open, **When** the user selects a category and/or account filter, **Then** the list and the money-in/out/net stats recompute for the filtered set.
3. **Given** filters match no transactions, **When** the list renders, **Then** a "No transactions found" empty state is shown.
4. **Given** a transaction row, **When** the user clicks it, **Then** a detail drawer opens showing amount, merchant, note, category, date, time, account, status, and the parsed bank SMS.
5. **Given** the detail drawer, **When** the user deletes the transaction, **Then** it is removed from the list and a "Transaction deleted" toast appears.

---

### User Story 4 - Understand where my money goes (Priority: P2)

A user opens **Analytics** to understand spending. They see headline stats (total spent with month-over-month delta, per-day average, top category, transaction count), a donut of spending by category with a percentage legend, horizontal category bars, a spending-vs-income trend chart, and a top-merchants list. A period control and an Export action are present.

**Why this priority**: Analytics turns the raw data into insight — a primary reason to use a tracking app — but is a read-only view layered on the same data.

**Independent Test**: Open Analytics and confirm all stat cards, the donut + legend percentages, category bars, the trend chart, and top merchants render with the mock data and animate in.

**Acceptance Scenarios**:

1. **Given** Analytics is open, **When** it renders, **Then** total spent, per-day average, top category, and transaction count are shown, each with a supporting subtitle.
2. **Given** Analytics is open, **When** the donut renders, **Then** each category's share is shown as a percentage in the legend and the center shows the total.
3. **Given** Analytics is open, **When** the user clicks Export, **Then** a "demo only" toast is shown (no real export occurs).

---

### User Story 5 - Manage budgets and savings goals (Priority: P2)

A user opens **Budgets & goals** to see an overall budget ring (percent used, over/under status), Fin's plain-language read on their budgets, per-category budgets they can adjust, and savings goals with progress they can add funds to. They can create a new goal (name, target amount, icon) and edit a category's monthly limit (with quick-amount chips). Adding funds to a goal advances its progress; reaching the target marks the goal complete.

**Why this priority**: Budgets and goals are how the user acts on their data; valuable but secondary to seeing and recording activity.

**Independent Test**: Open Budgets, edit a category limit and confirm it updates, add funds to a goal and confirm progress advances, create a new goal and confirm it appears.

**Acceptance Scenarios**:

1. **Given** Budgets is open, **When** total spending exceeds the total limit, **Then** the overall ring and status pill indicate "over" in the negative color.
2. **Given** a category budget row, **When** the user edits the limit and saves, **Then** the row reflects the new limit and a "Budget updated" toast appears.
3. **Given** a savings goal, **When** the user adds funds, **Then** the goal's progress ring and amount advance and a confirmation toast appears; **When** the saved amount reaches the target, **Then** the add action shows "Goal reached" and is disabled.
4. **Given** the New goal modal, **When** the user enters a valid name and positive target and picks an icon, **Then** the goal is created and appears in the goals list.

---

### User Story 6 - Ask the Fin AI assistant (Priority: P3)

A user opens **Ask Fin** (a dedicated chat) to ask about their money. They are greeted, offered suggestion chips, and can type a question. After a brief typing indicator, Fin replies with a canned answer matched to their intent (spending breakdown, affordability, goal pace, subscriptions), optionally including bullet points, an inline category chart, or a highlighted note.

**Why this priority**: The AI assistant is a differentiator and a marketed feature, but in this UI-only build it returns scripted responses, so it's a supporting journey.

**Independent Test**: Open Ask Fin, send each suggestion chip and a few free-text questions, and confirm a relevant scripted reply (with any bullets/chart/note) appears after a typing indicator.

**Acceptance Scenarios**:

1. **Given** Ask Fin is open with only the greeting, **When** the user clicks a suggestion chip, **Then** that question is sent and a matching reply appears.
2. **Given** the user sends a question containing intent keywords (e.g. "where did my money go"), **When** Fin responds, **Then** the reply matches that intent and may include a category chart and bullets.
3. **Given** a reply is being generated, **When** the user waits, **Then** an animated typing indicator is shown until the reply appears.

---

### User Story 7 - Manage connected accounts (Priority: P3)

A user opens **Accounts** to see total net worth split into assets and liabilities, plus a card per connected account (bank-colored gradient header, masked card number, balance, transaction count, and the SMS sender it's linked via). They can start linking another account, choosing from a grid of supported Egyptian banks/wallets; in this build, "linking" shows a confirmation toast only.

**Why this priority**: Accounts contextualize the numbers, but the core data is already surfaced elsewhere.

**Independent Test**: Open Accounts and confirm the net-worth summary, one card per mock account with correct balances/colors, and a Link-account flow that opens the bank grid and shows a toast on selection.

**Acceptance Scenarios**:

1. **Given** Accounts is open, **When** it renders, **Then** total net worth, total assets, and total liabilities are shown, and each account card shows its bank, masked number, type, balance, transaction count, and SMS sender.
2. **Given** the Link account modal, **When** the user selects a bank, **Then** a "linked — reading SMS" toast appears and the modal closes (no real account is added).

---

### User Story 8 - Personalize appearance and review settings (Priority: P3)

A user can switch between **light and dark** themes and choose one of four **accent colors** (Evergreen, Deep Sea, Iris, Copper). The chosen accent cascades across the entire UI — charts, donut ramp, progress bars, sidebar highlights, buttons, and the Fin avatar. The theme toggle is in the topbar; theme and accent are also exposed in **Settings**, alongside the user profile, notification preferences, privacy/preferences (SMS auto-parsing, biometric lock, currency, export), and a log-out action (demo only).

**Why this priority**: Personalization is polish and adds delight, but the app is fully usable at its defaults (light theme, Evergreen accent).

**Independent Test**: Toggle dark mode from the topbar and from Settings; select each accent and confirm the whole UI (charts, highlights, actions) recolors consistently without a reload.

**Acceptance Scenarios**:

1. **Given** any screen, **When** the user toggles the theme control, **Then** the entire UI switches between light and dark.
2. **Given** Settings appearance options, **When** the user selects an accent, **Then** the selected accent is highlighted and all accent-driven elements across the app recolor.
3. **Given** Settings, **When** the user toggles a notification or privacy preference, **Then** the toggle reflects the new state (in-session only).

---

### User Story 9 - Sign in or create an account (mock) (Priority: P2)

A user arrives at a **login** screen (the app's entry point) where they can sign in, or switch to a **sign-up** screen to create an account. Because this is a UI-only build, no real authentication occurs — any input is accepted — and submitting routes the user into the Overview dashboard. Logging out from Settings returns them to the login screen.

**Why this priority**: Auth is the entry gate and matches the product framing ("the dashboard you log into"), and the constitution treats authentication as a critical flow — but in this build it is mock and trivial, so the Overview (US1) remains the MVP-defining value.

**Independent Test**: Launch the app, confirm the login screen appears first, switch to sign-up and back, submit a form, and confirm arrival at the Overview; then log out from Settings and confirm return to the login screen.

**Acceptance Scenarios**:

1. **Given** the app is launched fresh, **When** it loads, **Then** the mock login screen is shown as the entry point.
2. **Given** the login screen, **When** the user switches to sign-up and back, **Then** the corresponding form is shown each time.
3. **Given** either auth form, **When** the user submits, **Then** they are routed into the Overview dashboard (no credentials are validated).
4. **Given** the user is in the dashboard, **When** they log out from Settings, **Then** they are returned to the login screen.

---

### Edge Cases

- **Over-budget categories**: budgets exceeding their limit must render in the negative color with an "over by" amount, and the overall budget ring must reflect an over-budget total.
- **Income transactions**: the Add-transaction wizard must skip the category step for income, label fields appropriately ("Amount received", "Source", "Deposit to"), and show the amount as positive.
- **Empty/zero amount or missing merchant**: the wizard must block advancing/confirming until required fields are valid.
- **No filter matches**: Activity must show a friendly empty state rather than a blank list.
- **Goal reached**: a savings goal at or above its target must disable further "add funds" and show a "Goal reached" state.
- **Reduced motion / charts off-screen**: charts that animate "in view" must still settle to their full state (no permanently blank charts).
- **Long merchant/account names**: lists and rows must truncate gracefully without breaking layout.
- **Reload**: a reload preserves the chosen theme and accent (persisted via local browser storage) but returns all other state — transactions, budgets, goals, preference toggles, and auth/session — to seeded defaults; this is expected in this build.
- **Small viewports**: at mobile/tablet widths the layout must reflow with no horizontal scrolling, clipped content, or overlap; multi-column grids collapse to fewer columns and the sidebar is replaced by a fixed bottom navigation bar.

## Requirements *(mandatory)*

### Functional Requirements

**Navigation & shell**

- **FR-001**: The app MUST present a persistent left **sidebar** (at desktop widths) containing the OpenFin brand, primary navigation (Overview, Activity, Analytics, Budgets, Ask Fin — with an attention badge on Ask Fin), secondary navigation (Accounts, Settings), an "OpenFin Plus" upgrade nudge, and a user identity card. On mobile widths the sidebar MUST be replaced by a fixed **bottom navigation bar** exposing the primary destinations (see FR-043).
- **FR-002**: The app MUST present a **topbar** containing a global search field (with a ⌘K affordance), the current date, a theme toggle, a notifications control (with an unread badge), and an "Add transaction" button. The global search field MUST be functional (see FR-042); the notifications control is presentational in this build.
- **FR-003**: Selecting a sidebar item MUST switch the main content to that section and visually mark the active item.
- **FR-004**: The active section's content MUST scroll independently beneath the sticky topbar.

**Overview**

- **FR-005**: The Overview MUST show a time-of-day greeting using the user's first name and an AI summary line.
- **FR-006**: The Overview MUST show stat cards for **net worth** (with a positive-change pill and a sparkline), **spent this month** (amount vs. total budget, percent used, amount remaining, and days left in the month), and **projected savings** (progress ring + amount remaining to target).
- **FR-007**: The Overview MUST show a 6-month **spending-trend** area chart (spent line + dashed income line, legend, and a delta vs. the previous month), a **by-category donut** with the top categories listed, the **connected accounts** list, the **recent transactions** list (most recent first), a **Fin** panel (insight + suggestion chips + an "ask" entry), **category budgets** bars, and **savings goals** rings.
- **FR-008**: Card action links on the Overview MUST navigate to the corresponding section (Analytics, Activity, Accounts, Budgets, Ask Fin) or open the relevant overlay (New goal).
- **FR-009**: The Overview MUST provide a Week/Month/Year period control.

**Add transaction**

- **FR-010**: The system MUST provide an Add-transaction flow as a **3-step wizard**: (1) type toggle (Expense/Income) + amount entry with quick-amount chips, (2) category selection from a visual grid, (3) merchant/source, account selection, date, optional note, and a live preview.
- **FR-011**: For income, the wizard MUST skip the category step and relabel fields for incoming money.
- **FR-012**: The wizard MUST display a step progress indicator and recap pills of prior choices, allow navigating back to any completed step, and reset its fields each time it is opened.
- **FR-013**: The wizard MUST prevent advancing past the amount step until a positive amount is entered and MUST prevent final submission until a merchant/source is provided.
- **FR-014**: On submission, the system MUST add the transaction to the in-memory list (newest first), close the wizard, show a confirmation toast, and reflect the change in dependent figures (spent total, category donut, recent/activity lists).

**Activity & transaction detail**

- **FR-015**: Activity MUST show money-in, money-out, and net summary stats computed from the currently filtered transactions.
- **FR-016**: Activity MUST support free-text search (merchant/note) and filtering by category and by account, and MUST display a transaction count that indicates when results are filtered.
- **FR-017**: Activity MUST group transactions by date with relative date labels ("Today", "Yesterday", otherwise a full date) and a per-day net total.
- **FR-018**: Activity MUST show an empty state when no transactions match the active filters.
- **FR-019**: Selecting a transaction MUST open a detail drawer showing the signed amount, merchant, note, category, date, time, account, cleared status, and the original **parsed bank SMS**, plus Split, Recategorize (demo only), and Delete actions.
- **FR-020**: Deleting a transaction from the drawer MUST remove it from the list and show a confirmation toast.

**Analytics**

- **FR-021**: Analytics MUST show headline stats (total spent with month-over-month delta, per-day average, top category, transaction count), a category donut with percentage legend and total in the center, horizontal category bars, a spending-vs-income trend chart, and a top-merchants list.
- **FR-022**: Analytics MUST provide a period control and an Export action (demo only — shows a toast).

**Budgets & goals**

- **FR-023**: Budgets MUST show an overall budget ring (percent used) with an over/under status pill, and a Fin-generated plain-language read of the user's budgets.
- **FR-024**: Budgets MUST list per-category budgets (icon, spent vs. limit, progress bar, over/under styling) with an edit affordance per category.
- **FR-025**: Editing a category budget MUST allow setting a new monthly limit (with quick-amount chips) and reflect the new limit on save with a toast.
- **FR-026**: Budgets MUST list savings goals (progress ring, saved vs. target, percent) with an "add funds" action; adding funds MUST advance progress and toast, and a goal at/above target MUST show a completed/disabled state.
- **FR-027**: The system MUST allow creating a new savings goal with a name, a positive target amount, and a chosen icon.

**Ask Fin**

- **FR-028**: Ask Fin MUST present a chat seeded with a greeting and suggestion chips, accept typed questions and chip selections, show a typing indicator, and return an intent-matched scripted reply that may include bullets, an inline category chart, and a highlighted note.

**Accounts**

- **FR-029**: Accounts MUST show total net worth split into assets and liabilities, and one card per connected account showing bank, masked number, type, balance (negative balances styled as liabilities), transaction count, and the SMS sender it is linked via.
- **FR-030**: Accounts MUST provide a Link-account flow that presents a grid of supported Egyptian banks/wallets; selecting one shows a confirmation toast (no real account is added in this build).

**Settings & personalization**

- **FR-031**: The system MUST support light and dark themes, toggleable from both the topbar and Settings, applied across the entire UI. The selected theme MUST persist across page reloads (local browser storage).
- **FR-032**: The system MUST offer four accent colors (Evergreen, Deep Sea, Iris, Copper); the active accent MUST cascade to charts, the category color ramp, progress bars, sidebar highlights, buttons, and the Fin avatar. The selected accent MUST persist across page reloads (local browser storage).
- **FR-033**: Settings MUST present the user profile, notification preferences (bill reminders, large-purchase alerts, weekly summary, Fin nudges), appearance (theme + accent), and preferences/privacy (SMS auto-parsing, biometric lock, currency display, data export), plus a log-out action that returns the user to the mock login screen (see FR-041). Profile edit and export are demo-only.

**Presentation & feedback**

- **FR-034**: All monetary values MUST be formatted as Egyptian Pounds (E£), with signed/decimal variants where appropriate (e.g. signed amounts in lists, two decimals in the transaction detail).
- **FR-035**: The UI MUST use motion as specified by the design: count-up headline numbers, charts that draw in when scrolled into view, staggered card entrances, animated progress rings/bars, and spring-animated modals, drawers, and toasts.
- **FR-036**: Transient feedback for actions (add/delete/update/link/export/etc.) MUST be delivered via a toast notification.
- **FR-037**: Modals and drawers MUST be dismissible by clicking the backdrop, the close control, or pressing Escape.

**Data scope**

- **FR-038**: The app MUST run entirely on bundled **mock data** (sample user, accounts, transactions, budgets, goals, trend, insights, and chat content); no network, backend, real authentication, or persistence is required.
- **FR-039**: Stateful interactions (adding/deleting transactions, editing budgets, adding/creating goals, preference toggles) MUST update the in-session view immediately. Only the theme and accent selections persist across reloads (local browser storage); all other state resets to seeded defaults on reload.

**Authentication (mock)**

- **FR-040**: The app MUST present mock **login** and **sign-up** screens as its entry point. These do not perform real authentication — any input is accepted — and submitting routes the user into the dashboard (Overview).
- **FR-041**: The mock auth screens MUST allow switching between the login and sign-up forms, and a log-out action MUST return the user to the login screen.

**Global search**

- **FR-042**: The topbar global search MUST be functional: entering a query MUST surface matching transactions and accounts and allow the user to navigate to a result (e.g., opening the transaction detail or the relevant section). The notifications control remains presentational.

**Responsive layout**

- **FR-043**: The UI MUST be fully responsive across mobile, tablet, and desktop widths with no horizontal scrolling, clipped content, or overlapping elements at any supported width. Multi-column (bento/grid) layouts MUST collapse to fewer columns on smaller widths, and the desktop sidebar MUST be replaced by a fixed bottom navigation bar at mobile widths. Touch targets MUST remain adequately sized on small screens.

### Key Entities *(include if feature involves data)*

- **User**: The account holder shown throughout the app — name, first name, email, initials, membership note.
- **Account**: A connected bank, card, or wallet — bank name, display label, last-4, type (Credit card / Debit card / Savings / Wallet), brand color/gradient, linked SMS sender, and balance (may be negative for credit/liabilities).
- **Transaction**: A money movement, "parsed" from a bank SMS — id, category, merchant, note, signed amount, account, date, time, and the raw SMS text it was derived from.
- **Category**: A spending/income classification — key, display label, icon, and color tone (used to build the accent-derived color ramp).
- **Budget**: A per-category monthly spending plan — category, limit, and amount spent (may exceed the limit).
- **SavingsGoal**: A target the user saves toward — id, name, icon, target amount, and amount saved.
- **Insight**: An AI/ambient note about the user's finances — kind, icon, title, body, suggested action, and tone (drives the Fin panel and budget reads).
- **ChatMessage / Reply**: Ask Fin conversation content — seeded greeting, suggestion prompts, and intent-keyed scripted replies (text, optional bullets, optional inline chart, optional note).
- **Trend point**: A month's aggregate spend and income (drives the trend chart).
- **Theme & Accent preference**: The active light/dark mode and accent-color selection that drive the app's visual tokens.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can reach any of the seven sections (Overview, Activity, Analytics, Budgets, Ask Fin, Accounts, Settings) from the sidebar in a single click.
- **SC-002**: A user can add a new expense or income through the wizard in under 30 seconds, and the new transaction appears at the top of the recent/activity lists and is reflected in spending totals and the category donut immediately.
- **SC-003**: Switching between light and dark themes and among all four accent colors recolors the entire UI (charts, highlights, actions) consistently and without a page reload, 100% of the time, and the chosen theme and accent persist across a page reload.
- **SC-004**: Searching and filtering Activity by merchant/note, category, and account narrows the list and recomputes the money-in/out/net stats to match the visible set, and shows an empty state when nothing matches.
- **SC-005**: 100% of the screens, overlays, and states present in the source design (7 sections + Add-transaction wizard, transaction detail drawer, new-goal modal, edit-budget modal, link-account modal, and toasts) are recreated with visual parity in both light and dark themes.
- **SC-006**: All monetary figures display as correctly formatted Egyptian Pound values, and no chart, ring, or count-up element remains blank after its entrance animation.
- **SC-007**: Editing a budget limit, adding funds to a goal, creating a goal, and deleting a transaction each update the relevant view immediately and surface a confirmation toast.
- **SC-008**: A first-time viewer can identify their net worth, monthly spend-vs-budget, and savings progress from the Overview within 10 seconds of the dashboard loading.
- **SC-009**: The app renders with no horizontal scrolling, clipped content, or overlapping elements at mobile, tablet, and desktop widths; on mobile the bottom navigation provides one-tap access to the primary sections.
- **SC-010**: A user can enter the dashboard from the mock login (or sign-up) screen in under 15 seconds, and logging out returns them to the login screen.
- **SC-011**: Typing a merchant, category, or account term in the global search surfaces matching transactions/accounts and lets the user open a result.

## Assumptions

- **UI-only, mock data**: This build implements presentation and in-session interactivity only. There is no backend, real authentication, SMS ingestion, or persistence; reloading the app resets to seeded defaults.
- **Scope is the web app**: Only the desktop web experience (`web/OpenFin Web.html`) is in scope. The mobile app that also appears in the design bundle is out of scope for this feature.
- **Mock authentication in scope**: The app includes mock **login** and **sign-up** screens as its entry point (resolved in Clarifications). They do not perform real authentication — any input is accepted — and route into the Overview; logging out returns to the login screen. Real authentication, credential validation, and sessions are deferred to a later (non-UI) phase. (The screens are net-new UI, as the design bundle contains none.)
- **Fully responsive layout**: Per the constitution (Principle VI) and the Clarifications, the UI is fully responsive across mobile, tablet, and desktop. The desktop layout follows the design (≈260px sidebar, content up to ≈1360px); on mobile the sidebar is replaced by a fixed bottom navigation bar and multi-column grids collapse to fewer columns. Exact breakpoints and intermediate layouts are an implementation/planning concern, but no width may produce horizontal scrolling, clipping, or overlap.
- **Single design direction**: Aside from the theme (light/dark) and accent (4 options) personalization, there are no design variants to toggle.
- **Transaction detail is the parsed-SMS drawer**: The final transaction detail view is the parsed-SMS detail drawer (amount, details, original SMS, actions). An earlier "digital receipt" exploration from the design conversation was reverted and is not part of this scope.
- **Functional search; presentational notifications**: Per the Clarifications, the topbar global search is functional — it surfaces and opens matching transactions and accounts. The notifications control remains presentational (no real feed). Split, Recategorize, Export, Edit profile, and real bank linking remain demo-only and surface a toast rather than performing the action; log out is wired to return to the mock login screen.
- **Localization & currency**: The UI is English (left-to-right) and the currency is fixed to Egyptian Pound (E£); multi-currency and localization are out of scope.
- **Theme/accent persistence**: Theme and accent selections apply live and persist across reloads via local browser storage. All other state (transactions, budgets, goals, preference toggles, auth/session) is in-session and resets on reload.
- **Visual fidelity is the bar**: Success is measured against faithful recreation of the handoff design's visual output and interactions; the prototype's internal structure does not need to be copied, only its appearance and behavior.
