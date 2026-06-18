package com.example.openfin.feature.transactions.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.openfin.core.network.ApiResult
import com.example.openfin.data.Account
import com.example.openfin.data.Category
import com.example.openfin.data.Tx
import com.example.openfin.feature.accounts.data.AccountRepository
import com.example.openfin.feature.categories.data.CategoryRepository
import com.example.openfin.feature.transactions.data.TransactionRepository
import com.example.openfin.feature.transactions.domain.TxDraft
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock

data class TxScreenState(
    val transactions: List<Tx> = emptyList(),
    val expenseCategories: List<Category> = emptyList(),
    val incomeCategories: List<Category> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

/** Shared across Home + Activity + the add/detail sheets (single source for the tx loop). */
class TransactionsViewModel(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository,
) : ViewModel() {

    private val status = MutableStateFlow(Status(loading = true))

    val state: StateFlow<TxScreenState> = combine(
        transactionRepository.observeUi(),
        categoryRepository.observeByType("expense"),
        categoryRepository.observeByType("income"),
        accountRepository.observeUi(),
        status,
    ) { txs, expense, income, accounts, st ->
        TxScreenState(txs, expense, income, accounts, st.loading, st.error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TxScreenState(loading = true))

    init { refresh() }

    fun refresh() = viewModelScope.launch {
        status.value = Status(loading = true)
        // categories + accounts first so transactions resolve names/visuals
        categoryRepository.refresh()
        accountRepository.refresh()
        val r = transactionRepository.refresh()
        status.value = Status(loading = false, error = (r as? ApiResult.Error)?.message)
    }

    // Add/edit/delete are OPTIMISTIC: the repository writes Room first and returns immediately,
    // so the row appears/updates instantly. We deliberately do NOT toggle [loading] here — that
    // flag drives the pull-to-refresh spinner, and firing it on every write is what made the UI
    // flicker. Only [refresh] (the user-pull / init path) owns the spinner. We surface errors only.
    fun addTransaction(draft: TxDraft) = viewModelScope.launch {
        val r = transactionRepository.create(draft, Clock.System.now().toString())
        if (r is ApiResult.Error) status.value = status.value.copy(error = r.message)
        else pushPending()
    }

    fun deleteTransaction(id: String) = viewModelScope.launch {
        transactionRepository.delete(id)
        pushPending()
    }

    /** Edit an existing transaction (transactionType is immutable on the backend). */
    fun updateTransaction(id: String, categoryId: String, merchant: String, amount: Double, note: String?) =
        viewModelScope.launch {
            val name = merchant.trim().take(25)
            val r = transactionRepository.update(
                id = id, categoryId = categoryId, title = name, shopName = name,
                amount = amount, note = note?.trim()?.ifEmpty { null }, dateIso = null,
            )
            if (r is ApiResult.Error) status.value = status.value.copy(error = r.message)
            else pushPending()
        }

    /**
     * Silently flush queued writes to the backend so a change made on the phone shows up the moment
     * the website (same account) refreshes — instead of waiting up to 15 min for the periodic sync.
     * Deliberately does NOT touch [Status.loading] (no spinner) and relies on the atomic reconcile in
     * [TransactionRepository.refresh] to swap optimistic rows for server rows without flicker.
     */
    private fun pushPending() = viewModelScope.launch { transactionRepository.refresh() }

    private data class Status(val loading: Boolean = false, val error: String? = null)
}
