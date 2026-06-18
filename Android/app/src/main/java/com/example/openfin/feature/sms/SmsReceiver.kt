package com.example.openfin.feature.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.openfin.feature.sms.work.SmsParseWorker

/**
 * Fires on every inbound SMS (manifest-registered, guarded by BROADCAST_SMS). onReceive runs on
 * the main thread with a ~10s budget, so it does NO parsing — it concatenates multipart parts and
 * hands the body to WorkManager, which runs the (networked) Groq parse on a background thread.
 */
class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        if (messages.isEmpty()) return

        val first = messages.first()
        val sender = first.displayOriginatingAddress ?: first.originatingAddress ?: ""
        val body = messages.joinToString("") { it.displayMessageBody ?: it.messageBody ?: "" }
        val ts = runCatching { first.timestampMillis }.getOrDefault(System.currentTimeMillis())
        if (body.isBlank()) return

        Log.i("SmsReceiver", "SMS from '$sender' (${body.length} chars) → enqueue parse")

        val request = OneTimeWorkRequestBuilder<SmsParseWorker>()
            .setInputData(
                workDataOf(
                    SmsParseWorker.KEY_SENDER to sender,
                    SmsParseWorker.KEY_BODY to body,
                    SmsParseWorker.KEY_TS to ts,
                ),
            )
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()

        // APPEND_OR_REPLACE so a burst of SMS parses sequentially instead of racing.
        WorkManager.getInstance(context)
            .enqueueUniqueWork("sms_parse", ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }
}
