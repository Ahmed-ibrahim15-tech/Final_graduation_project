package com.example.openfin.feature.sms.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.openfin.feature.accounts.data.AccountRepository
import com.example.openfin.feature.budgets.data.BudgetRepository
import com.example.openfin.feature.categories.data.CategoryRepository
import com.example.openfin.feature.transactions.data.TransactionRepository

/**
 * Periodic background sync (process-death resilient). Drains the offline Outbox and reconciles
 * Room with the backend — including SMS-imported transactions queued while the app was closed.
 * Constructor-injected by Koin's WorkManagerFactory.
 */
class SyncWorker(
    appContext: Context,
    params: WorkerParameters,
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
    private val budgetRepository: BudgetRepository,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        // Repositories return ApiResult (no throw); a failed pull simply no-ops until the next run.
        categoryRepository.refresh()
        accountRepository.refresh()
        transactionRepository.refresh() // also drains the Outbox (pushes queued SMS transactions)
        budgetRepository.refresh()      // drains queued budget create/edit/delete
        return Result.success()
    }

    companion object { const val UNIQUE = "openfin_periodic_sync" }
}
