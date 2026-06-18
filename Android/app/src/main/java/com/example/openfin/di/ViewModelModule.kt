package com.example.openfin.di

import com.example.openfin.AppViewModel
import com.example.openfin.feature.accounts.ui.AccountViewModel
import com.example.openfin.feature.assistant.ui.AssistantViewModel
import com.example.openfin.feature.auth.ui.AuthViewModel
import com.example.openfin.feature.budgets.ui.BudgetsViewModel
import com.example.openfin.feature.transactions.ui.TransactionsViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { AppViewModel(get(), get()) }
    viewModel { AuthViewModel(get()) }
    viewModel { AccountViewModel(get(), get()) }
    viewModel { TransactionsViewModel(get(), get(), get()) }
    viewModel { BudgetsViewModel(get(), get(), get()) }
    viewModel { AssistantViewModel(get()) }
}
