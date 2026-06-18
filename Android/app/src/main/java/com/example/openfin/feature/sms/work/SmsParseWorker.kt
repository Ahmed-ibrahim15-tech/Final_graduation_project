package com.example.openfin.feature.sms.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.openfin.feature.sms.data.SmsImportRepository
import com.example.openfin.feature.transactions.data.TransactionRepository

/**
 * Parses one received SMS off the main thread (constructor-injected by Koin's WorkManagerFactory).
 * Transient parse failures (network/Groq) are retried a few times; a clearly non-financial SMS
 * is a clean success (nothing to do).
 *
 * On a successful import we immediately [TransactionRepository.refresh] to PUSH the new transaction
 * to the backend, so it's visible the moment the website (same account) refreshes — instead of
 * waiting for the next periodic sync or a foreground pull-to-refresh.
 */
class SmsParseWorker(
    appContext: Context,
    params: WorkerParameters,
    private val importRepository: SmsImportRepository,
    private val transactionRepository: TransactionRepository,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val body = inputData.getString(KEY_BODY) ?: return Result.success()
        val sender = inputData.getString(KEY_SENDER).orEmpty()
        val ts = inputData.getLong(KEY_TS, System.currentTimeMillis())

        return when (val outcome = importRepository.importSms(sender, body, ts)) {
            is SmsImportRepository.Outcome.Imported -> {
                // Drain the Outbox now (pushes this SMS transaction) so cross-device sync is instant.
                transactionRepository.refresh()
                Result.success()
            }
            is SmsImportRepository.Outcome.Ignored ->
                if (outcome.reason.contains("parse failed") && runAttemptCount < 3) Result.retry()
                else Result.success()
        }
    }

    companion object {
        const val KEY_SENDER = "sender"
        const val KEY_BODY = "body"
        const val KEY_TS = "ts"
    }
}
