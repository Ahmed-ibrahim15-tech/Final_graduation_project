package com.example.openfin.feature.sms.work

import android.content.Context
import android.provider.Telephony
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.openfin.feature.sms.data.SmsImportRepository

/**
 * One-time backfill: reads the most recent inbox SMS (READ_SMS) and runs each through the same
 * import pipeline, so historical bank alerts become transactions too. Runs after the user grants
 * SMS access. Non-financial messages are filtered out by the importer.
 */
class SmsBackfillWorker(
    appContext: Context,
    params: WorkerParameters,
    private val importRepository: SmsImportRepository,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val cols = arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE)
        val cursor = runCatching {
            applicationContext.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI, cols, null, null, "${Telephony.Sms.DATE} DESC",
            )
        }.getOrNull() ?: return Result.success()

        var processed = 0
        cursor.use { c ->
            val ai = c.getColumnIndex(Telephony.Sms.ADDRESS)
            val bi = c.getColumnIndex(Telephony.Sms.BODY)
            val di = c.getColumnIndex(Telephony.Sms.DATE)
            while (c.moveToNext() && processed < MAX_BACKFILL) {
                val sender = if (ai >= 0) c.getString(ai).orEmpty() else ""
                val body = if (bi >= 0) c.getString(bi).orEmpty() else ""
                val ts = if (di >= 0) c.getLong(di) else System.currentTimeMillis()
                if (body.isNotBlank()) {
                    runCatching { importRepository.importSms(sender, body, ts) }
                    processed++
                }
            }
        }
        Log.i("SmsBackfill", "Backfill scanned $processed inbox messages")
        return Result.success()
    }

    private companion object { const val MAX_BACKFILL = 20 }
}
