package com.example.openfin.di

import com.example.openfin.feature.sms.data.SmsImportRepository
import com.example.openfin.feature.sms.data.SmsTransactionParser
import com.example.openfin.feature.sms.work.SmsBackfillWorker
import com.example.openfin.feature.sms.work.SmsParseWorker
import com.example.openfin.feature.sms.work.SyncWorker
import org.koin.androidx.workmanager.dsl.worker
import org.koin.dsl.module

/** SMS→transaction engine: Groq parser, import orchestrator, and the two WorkManager workers. */
val smsModule = module {
    single { SmsTransactionParser(get(), get()) }
    single { SmsImportRepository(get(), get(), get(), get()) }

    // worker { } injects Context + WorkerParameters as the first two get()s; the rest are Koin deps.
    worker { SmsParseWorker(get(), get(), get(), get()) }
    worker { SmsBackfillWorker(get(), get(), get()) }
    worker { SyncWorker(get(), get(), get(), get(), get(), get()) }
}
