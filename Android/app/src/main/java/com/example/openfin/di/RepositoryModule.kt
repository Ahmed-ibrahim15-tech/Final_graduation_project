package com.example.openfin.di

import com.example.openfin.feature.accounts.data.AccountRepository
import com.example.openfin.feature.assistant.data.AssistantRepository
import com.example.openfin.feature.auth.data.AuthRepository
import com.example.openfin.feature.categories.data.CategoryRepository
import com.example.openfin.feature.budgets.data.BudgetRepository
import com.example.openfin.feature.budgets.data.GoalRepository
import com.example.openfin.feature.transactions.data.TransactionRepository
import org.koin.dsl.module

val repositoryModule = module {
    single { AuthRepository(get(), get(), get(), get(), get()) }
    single { CategoryRepository(get(), get(), get()) }
    single { AccountRepository(get(), get(), get(), get()) }
    single { TransactionRepository(get(), get(), get(), get()) }
    single { BudgetRepository(get(), get(), get(), get()) }
    single { GoalRepository(get(), get(), get()) }
    single { AssistantRepository(get(), get()) }
}
