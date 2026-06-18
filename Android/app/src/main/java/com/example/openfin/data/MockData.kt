package com.example.openfin.data

/* ============================================================
   OpenFin — mock data (Egyptian context).
   Transactions are "parsed" from bank SMS. Mirrors data.jsx.
   ============================================================ */

val USER = User(
    name = "Yara Hassan",
    first = "Yara",
    email = "yara.hassan@gmail.com",
    initials = "YH",
    joined = "Member since 2024",
)

val CATS: Map<String, Category> = linkedMapOf(
    "income" to Category("income", "Income", "payments", "primary"),
    "groceries" to Category("groceries", "Groceries", "shopping_cart", "primary"),
    "dining" to Category("dining", "Dining & Cafés", "restaurant", "pop"),
    "transport" to Category("transport", "Transport", "directions_car", "tertiary"),
    "shopping" to Category("shopping", "Shopping", "shopping_bag", "secondary"),
    "bills" to Category("bills", "Bills & Utilities", "receipt_long", "tertiary"),
    "health" to Category("health", "Health", "medical_services", "error"),
    "fun" to Category("fun", "Entertainment", "sports_esports", "secondary"),
    "transfer" to Category("transfer", "Transfers", "swap_horiz", "secondary"),
)

/** Resolves a category by key (categoryId at runtime), backed by the live [CategoryCatalog]. */
fun cat(key: String): Category = CategoryCatalog.resolve(key)

val ACCOUNTS: List<Account> = listOf(
    Account("cib", "CIB", "CIB Credit", "4521", "Credit card", 0xFF7B1FA2, "CIB", -3240),
    Account("nbe", "NBE", "NBE Current", "0098", "Debit card", 0xFF1565C0, "NBE", 41250),
    Account("misr", "Banque Misr", "Misr Savings", "7733", "Savings", 0xFF2E7D32, "BanqueMisr", 86400),
    Account("vfc", "Vodafone Cash", "Vodafone Cash", "1180", "Wallet", 0xFFC62828, "VodaCash", 1860),
)

/** Resolves an account by id, backed by the live [AccountCatalog] (falls back gracefully). */
fun account(id: String): Account = AccountCatalog.resolve(id)

val TX: List<Tx> = listOf(
    Tx("t1", "income", "Acme Corp", "Salary — May", 18500, "nbe", "2026-06-03", "09:04",
        "NBE: Your account ***0098 has been credited EGP 18,500.00 SALARY ACME CORP. Avail bal EGP 41,250.00"),
    Tx("t2", "dining", "Talabat", "Food delivery", -214, "cib", "2026-06-03", "13:22",
        "CIB: Purchase of EGP 214.00 on card ***4521 at TALABAT.COM. Avail credit EGP 16,760.00"),
    Tx("t3", "transport", "Uber", "Trip · Maadi", -86, "cib", "2026-06-03", "08:41",
        "CIB: Purchase of EGP 86.00 on card ***4521 at UBER TRIP. Avail credit EGP 16,974.00"),
    Tx("t4", "groceries", "Seoudi Market", "Weekly shop", -742, "nbe", "2026-06-02", "19:10",
        "NBE: EGP 742.00 spent on card ***0098 at SEOUDI MARKET. Avail bal EGP 22,508.00"),
    Tx("t5", "bills", "Vodafone", "Mobile bill", -299, "vfc", "2026-06-02", "12:00",
        "Vodafone Cash: EGP 299.00 paid to VODAFONE POSTPAID from wallet ***1180."),
    Tx("t6", "fun", "Spotify", "Premium · monthly", -72, "cib", "2026-06-01", "06:30",
        "CIB: Recurring purchase EGP 72.00 on card ***4521 at SPOTIFY. Avail credit EGP 17,260.00"),
    Tx("t7", "shopping", "Noon", "Headphones", -1290, "cib", "2026-06-01", "21:48",
        "CIB: Purchase of EGP 1,290.00 on card ***4521 at NOON.COM. Avail credit EGP 17,332.00"),
    Tx("t8", "dining", "Cilantro", "Coffee", -95, "nbe", "2026-05-31", "10:15",
        "NBE: EGP 95.00 spent on card ***0098 at CILANTRO CAFE. Avail bal EGP 23,250.00"),
    Tx("t9", "groceries", "Carrefour", "Groceries", -1130, "nbe", "2026-05-30", "18:02",
        "NBE: EGP 1,130.00 spent on card ***0098 at CARREFOUR CITY. Avail bal EGP 24,380.00"),
    Tx("t10", "transport", "TotalEnergies", "Fuel", -650, "cib", "2026-05-30", "08:25",
        "CIB: Purchase of EGP 650.00 on card ***4521 at TOTAL STATION. Avail credit EGP 18,622.00"),
    Tx("t11", "transfer", "Omar K.", "InstaPay transfer", -500, "nbe", "2026-05-29", "20:33",
        "NBE: InstaPay transfer EGP 500.00 to OMAR KHALED from ***0098. Avail bal EGP 25,510.00"),
    Tx("t12", "health", "El Ezaby Pharmacy", "Pharmacy", -187, "nbe", "2026-05-29", "16:48",
        "NBE: EGP 187.00 spent on card ***0098 at EL EZABY PHARM. Avail bal EGP 26,010.00"),
    Tx("t13", "shopping", "B.TECH", "Kitchen blender", -2150, "misr", "2026-05-28", "14:12",
        "Banque Misr: EGP 2,150.00 spent on card ***7733 at B.TECH. Avail bal EGP 86,400.00"),
    Tx("t14", "dining", "Zooba", "Dinner", -385, "cib", "2026-05-27", "21:05",
        "CIB: Purchase of EGP 385.00 on card ***4521 at ZOOBA. Avail credit EGP 19,272.00"),
    Tx("t15", "bills", "Electricity Co.", "Utility bill", -430, "nbe", "2026-05-26", "11:30",
        "NBE: EGP 430.00 paid to ELEC DISTRIBUTION from ***0098. Avail bal EGP 26,440.00"),
)

val BUDGETS: List<Budget> = listOf(
    Budget("groceries", 4000, 3120),
    Budget("dining", 1500, 1840),
    Budget("transport", 800, 736),
    Budget("shopping", 2500, 1250),
    Budget("bills", 1800, 1158),
)

val GOALS: List<Goal> = listOf(
    Goal("g1", "Emergency fund", "savings", 50000, 32500, "primary"),
    Goal("g2", "iPhone 16 Pro", "smartphone", 65000, 21000, "tertiary"),
    Goal("g3", "Trip to Dahab", "beach_access", 12000, 9400, "pop"),
)

val SPEND_BY_CAT: List<SpendCat> = listOf(
    SpendCat("groceries", 3120),
    SpendCat("dining", 1840),
    SpendCat("shopping", 3440),
    SpendCat("bills", 1158),
    SpendCat("transport", 736),
    SpendCat("health", 187),
    SpendCat("transfer", 500),
)

val TREND: List<TrendPoint> = listOf(
    TrendPoint("Jan", 9800, 18500),
    TrendPoint("Feb", 11200, 18500),
    TrendPoint("Mar", 8600, 18500),
    TrendPoint("Apr", 12400, 19000),
    TrendPoint("May", 10100, 18500),
    TrendPoint("Jun", 4980, 18500),
)

val INSIGHTS: List<Insight> = listOf(
    Insight("i1", "alert", "trending_up", "Dining is up 23% this month",
        "You've spent E£1,840 on dining & cafés — about E£340 over your usual pace. Talabat alone is E£640.",
        "See breakdown", "pop"),
    Insight("i2", "bill", "event_upcoming", "Vodafone bill due in 3 days",
        "E£299 is usually charged on the 5th. Your Vodafone Cash wallet has enough — want a reminder?",
        "Remind me", "tertiary"),
    Insight("i3", "detect", "auto_awesome", "New recurring charge detected",
        "Spotify E£72/mo started on your CIB ••4521. I added it to your subscriptions.",
        "Manage subs", "primary"),
    Insight("i4", "save", "savings", "You could save ~E£1,200/mo",
        "Trimming food delivery to twice a week would free up roughly E£1,200 — enough to hit your Dahab goal a month early.",
        "Apply tip", "primary"),
)

val AI_SUMMARY_HEADLINE = "You're doing great this month"
val AI_SUMMARY_BODY = "Spending is 18% below your average and your salary just landed. On track to save E£3,400."

val CHAT_SEED: List<ChatMsg> = listOf(
    ChatMsg("c1", "ai",
        "Hi 👋 I'm Fin. I can see your accounts, budgets, goals and transactions — ask me anything about your money."),
)

val CHAT_SUGGESTIONS: List<String> = listOf(
    "Where did my money go this month?",
    "Am I on track with my budgets?",
    "How are my savings goals doing?",
    "What's my biggest spending category?",
)

val CHAT_REPLIES: Map<String, ChatReply> = mapOf(
    "money" to ChatReply(
        text = "Here's your June so far — E£4,980 spent across 14 transactions:",
        chart = "cats",
        bullets = listOf(
            "Shopping E£3,440 — mostly the B.TECH blender (E£2,150)",
            "Groceries E£3,120 — steady",
            "Dining E£1,840 — up 23%, watch this one",
        ),
    ),
    "afford" to ChatReply(
        text = "Yes — comfortably. After bills and your usual spend, you'll have about E£9,200 free this month. A E£5,000 purchase keeps you E£4,200 above your safety buffer.",
    ),
    "goal" to ChatReply(
        text = "To hit Trip to Dahab (E£12,000) you need E£2,600 more. If I move E£650/week from dining + transport savings, you'll get there in 4 weeks instead of 7.",
        bullets = listOf("Auto-move E£650 every Friday", "Round-up purchases to the goal"),
    ),
    "subs" to ChatReply(
        text = "I found 3 active subscriptions on your cards:",
        bullets = listOf(
            "Spotify — E£72/mo · CIB ••4521",
            "iCloud+ — E£49/mo · CIB ••4521",
            "Anghami — E£59/mo · NBE ••0098 (unused 2 months)",
        ),
        note = "Cancelling Anghami saves you E£708/year.",
    ),
    "default" to ChatReply(
        text = "I'm tracking 4 linked accounts and 14 transactions this month. Ask me about your spending, budgets, bills, or savings goals — I read every bank SMS so the numbers are always live.",
    ),
)

fun intentReply(text: String): ChatReply {
    val q = text.lowercase()
    return when {
        Regex("afford|can i buy|enough").containsMatchIn(q) -> CHAT_REPLIES.getValue("afford")
        Regex("goal|dahab|save|saving|faster").containsMatchIn(q) -> CHAT_REPLIES.getValue("goal")
        Regex("subscription|subs|forgot|recurring|cancel").containsMatchIn(q) -> CHAT_REPLIES.getValue("subs")
        Regex("where|money|spend|spent|go|breakdown|category").containsMatchIn(q) -> CHAT_REPLIES.getValue("money")
        else -> CHAT_REPLIES.getValue("default")
    }
}
