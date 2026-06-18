package com.example.openfin.feature.sms.data

import android.util.Log
import com.example.openfin.BuildConfig
import com.example.openfin.core.database.entity.CategoryEntity
import com.example.openfin.core.network.groq.GroqApi
import com.example.openfin.core.network.groq.GroqMessage
import com.example.openfin.core.network.groq.GroqRequest
import com.example.openfin.core.network.groq.GroqResponseFormat
import com.example.openfin.feature.sms.domain.SmsExtraction
import kotlinx.serialization.json.Json

/**
 * Turns a raw SMS body into a [SmsExtraction] using Groq (OpenAI-compatible chat completions in
 * JSON mode). The available categories are injected into the prompt so the model returns a real
 * categoryId of the correct type rather than a free-text guess.
 */
class SmsTransactionParser(
    private val api: GroqApi,
    private val json: Json,
) {
    suspend fun parse(body: String, categories: List<CategoryEntity>): SmsExtraction? {
        if (body.isBlank()) return null
        val request = GroqRequest(
            model = BuildConfig.GROQ_MODEL,
            temperature = 0.0,
            // gpt-oss-120b is a reasoning model — reasoning tokens share this budget, so give headroom.
            maxCompletionTokens = 1024,
            reasoningEffort = "low", // minimal reasoning: this is a short, well-specified extraction
            responseFormat = GroqResponseFormat("json_object"),
            messages = listOf(
                GroqMessage("system", SYSTEM_PROMPT),
                GroqMessage("user", userPrompt(body, categories)),
            ),
        )
        return try {
            val resp = api.chatCompletions(request)
            if (!resp.isSuccessful) {
                Log.w(TAG, "Groq HTTP ${resp.code()}: ${resp.errorBody()?.string()?.take(300)}")
                return null
            }
            val content = resp.body()?.choices?.firstOrNull()?.message?.content?.trim()
            if (content.isNullOrBlank()) return null
            json.decodeFromString(SmsExtraction.serializer(), stripFences(content))
        } catch (t: Throwable) {
            Log.w(TAG, "Groq parse failed: ${t.message}")
            null
        }
    }

    /** Defensive: some models wrap JSON in ```json fences despite json_object mode. */
    private fun stripFences(s: String): String {
        val t = s.trim()
        if (!t.startsWith("```")) return t
        return t.removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
    }

    private fun userPrompt(body: String, categories: List<CategoryEntity>): String {
        val catLines = categories.joinToString("\n") { "- ${it.id} | ${it.categoryName} | ${it.categoryType}" }
        return buildString {
            appendLine("Extract the transaction from this SMS as a single JSON object with EXACTLY these keys:")
            appendLine("""- "is_financial" (boolean): be LENIENT — true whenever the SMS mentions ANY amount of money (purchase, withdrawal, payment, transfer, salary, deposit, refund, fee, bill, subscription, even a quoted price). Only false when there is no money amount at all: a pure OTP/verification code, a pure greeting, or a pure ad with no price.""")
            appendLine("""- "transaction_type" (string): "expense" if money LEFT the account (purchase/withdrawal/payment/debit/sent), "income" if money ARRIVED (salary/deposit/credit/refund/received). If an amount is present but the direction is unclear, default to "expense". null only when there is no amount at all.""")
            appendLine("""- "amount" (number): the transacted amount as a positive number, no sign and no thousands separators (e.g. 1290.50). Do NOT treat verification/OTP codes, card numbers, reference numbers, phone numbers, dates, or balance-only figures as amounts. null only if there is no real money amount.""")
            appendLine("""- "currency" (string): short code such as "EGP","SAR","USD","AED". null if none.""")
            appendLine("""- "merchant" (string): the merchant / counterparty / income source in concise English, between 4 and 25 characters (e.g. "Talabat","Uber","Carrefour","Salary","InstaPay"). null if none.""")
            appendLine("""- "account_hint" (string): the bank or wallet named in the SMS (e.g. "CIB","NBE","Banque Misr","Vodafone Cash"). null if none.""")
            appendLine("""- "category_id" (string): the id of the SINGLE best-matching category from the list below whose type equals transaction_type. null if nothing fits.""")
            appendLine("""- "occurred_at" (string): ISO-8601 datetime if the SMS states one, else null.""")
            appendLine()
            appendLine("Categories (id | name | type):")
            appendLine(if (catLines.isBlank()) "(none provided)" else catLines)
            appendLine()
            appendLine("The SMS may be in Arabic or English. Reply with ONLY the JSON object.")
            appendLine("SMS:")
            appendLine("\"\"\"")
            appendLine(body.take(800))
            append("\"\"\"")
        }
    }

    private companion object {
        const val TAG = "SmsParser"
        const val SYSTEM_PROMPT =
            "You are a precise parser for bank and mobile-wallet SMS notifications from Egyptian and " +
                "Gulf banks, Vodafone Cash, InstaPay and similar services. You read Arabic and English. " +
                "You extract one money transaction and respond with ONLY a single minified JSON object — no prose, no code fences."
    }
}
