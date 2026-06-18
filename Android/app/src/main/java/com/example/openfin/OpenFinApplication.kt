package com.example.openfin

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.openfin.data.AccountCatalog
import com.example.openfin.data.CategoryCatalog
import com.example.openfin.di.appModules
import com.example.openfin.feature.accounts.data.AccountRepository
import com.example.openfin.feature.categories.data.CategoryRepository
import com.example.openfin.feature.sms.work.SyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin
import java.util.concurrent.TimeUnit

class OpenFinApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val categoryRepository: CategoryRepository by inject()
    private val accountRepository: AccountRepository by inject()

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@OpenFinApplication)
            workManagerFactory() // constructor-inject our CoroutineWorkers (SmsParseWorker / SyncWorker)
            modules(appModules)
        }
        // Keep the runtime category lookup in sync with the Room cache so cat(id) resolves everywhere.
        categoryRepository.observeUi()
            .onEach { CategoryCatalog.update(it) }
            .launchIn(appScope)
        accountRepository.observeUi()
            .onEach { AccountCatalog.update(it) }
            .launchIn(appScope)

        schedulePeriodicSync()
    }

    /** Background, process-death-resilient sync that also drains the offline Outbox. */
    private fun schedulePeriodicSync() {
        val request = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(this)
            .enqueueUniquePeriodicWork(SyncWorker.UNIQUE, ExistingPeriodicWorkPolicy.KEEP, request)
    }
}
