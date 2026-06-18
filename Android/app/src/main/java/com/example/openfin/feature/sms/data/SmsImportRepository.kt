package com.example.openfin.feature.sms.data

import android.util.Log
import com.example.openfin.core.database.dao.AccountDao
import com.example.openfin.core.database.dao.CategoryDao
import com.example.openfin.core.database.entity.AccountEntity
import com.example.openfin.core.database.entity.CategoryEntity
import com.example.openfin.feature.transactions.data.TransactionRepository
import com.example.openfin.feature.transactions.domain.TxDraft
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

/**
 * Turns a raw bank/wallet SMS into a real transaction: parse with [SmsTransactionParser] (Groq),
 * then map the extraction onto the user's actual categories/accounts within the backend's
 * constraints (category type must match, expense ≤ account balance, name 4–25 chars, amount > 0).
 */
class SmsImportRepository(
    private val parser: SmsTransactionParser,
    private val categoryDao: CategoryDao,
    private val accountDao: AccountDao,
    private val transactionRepository: TransactionRepository,
) {
    sealed interface Outcome {
        data class Imported(val merchant: String, val amount: Double, val type: String) : Outcome
        data class Ignored(val reason: String) : Outcome
    }

    suspend fun importSms(sender: String, body: String, receivedAtMillis: Long): Outcome {
        // No code-side filtering. Every SMS goes straight to the model — the AI is the sole judge of
        // whether it's a transaction. (Graduation demo: we trust the model, not hand-written rules.)
        val categories = categoryDao.getAll()
        val accounts = accountDao.getAll()
        if (categories.isEmpty()) return ignored("no categories cached yet")
        if (accounts.isEmpty()) return ignored("no accounts cached yet")

        val ex = parser.parse(body, categories) ?: return ignored("LLM parse failed")
        // The AI decides. If it says this isn't a transaction, we drop it; otherwise we import.
        if (!ex.isFinancial) return ignored("AI: not a transaction")
        // Amount + direction are whatever the AI extracted (needed to actually build the row).
        val amount = ex.amount?.takeIf { it > 0.0 } ?: return ignored("AI returned no amount")
        val type = if (ex.transactionType?.lowercase() == "income") "income" else "expense"

        val category = resolveCategory(ex.categoryId, type, categories)
            ?: return ignored("no $type category available")
        val account = resolveAccount(ex.accountHint ?: sender, type, amount, accounts)
        val name = sanitizeName(ex.merchant, type)
        val dateIso = normalizeDate(ex.occurredAt, receivedAtMillis)
        val note = buildString {
            append("Auto-imported from SMS")
            ex.accountHint?.takeIf { it.isNotBlank() }?.let { append(" · ").append(it) }
        }.take(120)

        val draft = TxDraft(
            accountId = account.id,
            categoryId = category.id,
            title = name,
            shopName = name,
            amount = amount,
            transactionType = type,
            note = note,
        )
        transactionRepository.createFromSms(draft, rawSms = body.trim(), dateIso = dateIso)
        Log.i(TAG, "Imported $type $name ${amount} (${account.accountName}/${category.categoryName})")
        return Outcome.Imported(name, amount, type)
    }

    private fun resolveCategory(id: String?, type: String, cats: List<CategoryEntity>): CategoryEntity? {
        cats.firstOrNull { it.id == id && it.categoryType == type }?.let { return it }
        val ofType = cats.filter { it.categoryType == type }
        val preferred = if (type == "income") listOf("salary", "income", "other")
        else listOf("shopping", "other", "miscellaneous", "general", "misc")
        preferred.forEach { p ->
            ofType.firstOrNull { it.categoryName.trim().lowercase().contains(p) }?.let { return it }
        }
        return ofType.firstOrNull()
    }

    private fun resolveAccount(hint: String, type: String, amount: Double, accounts: List<AccountEntity>): AccountEntity {
        val h = hint.lowercase()
        val tokens = h.split(Regex("[^\\p{L}\\p{N}]+")).filter { it.length >= 2 }
        val matches = accounts.filter { acc ->
            val nameTokens = acc.accountName.lowercase().split(Regex("[^\\p{L}\\p{N}]+")).filter { it.length >= 2 }
            tokens.any { t -> nameTokens.any { it.contains(t) || t.contains(it) } }
        }
        // The backend rejects an expense whose amount exceeds the account balance, so prefer a
        // covering match, then any match, then the richest account that can cover it.
        return matches.firstOrNull { type != "expense" || it.balance >= amount }
            ?: matches.firstOrNull()
            ?: accounts.filter { type != "expense" || it.balance >= amount }.maxByOrNull { it.balance }
            ?: accounts.maxByOrNull { it.balance }
            ?: accounts.first()
    }

    /** Backend requires title/shopName length 4..25. */
    private fun sanitizeName(raw: String?, type: String): String {
        val cleaned = raw?.trim()?.replace(Regex("\\s+"), " ")?.take(25).orEmpty()
        if (cleaned.length in 4..25) return cleaned
        if (cleaned.length > 25) return cleaned.take(25)
        val padded = (cleaned + " " + if (type == "income") "deposit" else "payment").trim()
        return if (padded.length in 4..25) padded else if (type == "income") "Income received" else "Card payment"
    }

    private fun normalizeDate(occurredAt: String?, receivedAtMillis: Long): String {
        occurredAt?.trim()?.let { t ->
            // Accept anything that parses as an instant; otherwise fall back to the receive time.
            runCatching { Instant.parse(t) }.getOrNull()?.let { return it.toString() }
            if (t.length == 10 && t[4] == '-') return "${t}T00:00:00Z"
        }
        return runCatching { Instant.fromEpochMilliseconds(receivedAtMillis) }
            .getOrElse { Clock.System.now() }.toString()
    }

    private fun ignored(reason: String): Outcome.Ignored {
        Log.d(TAG, "Ignored SMS: $reason")
        return Outcome.Ignored(reason)
    }

    private companion object { const val TAG = "SmsImport" }
}
