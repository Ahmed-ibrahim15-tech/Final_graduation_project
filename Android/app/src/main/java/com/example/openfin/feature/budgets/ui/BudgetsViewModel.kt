package com.example.openfin.feature.budgets.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.openfin.data.Budget
import com.example.openfin.data.Category
import com.example.openfin.data.Goal
import com.example.openfin.feature.budgets.data.BudgetRepository
import com.example.openfin.feature.budgets.data.GoalRepository
import com.example.openfin.feature.categories.data.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BudgetsUiState(
    val budgets: List<Budget> = emptyList(),
    val goals: List<Goal> = emptyList(),
    val expenseCategories: List<Category> = emptyList(),
    val loading: Boolean = false,
)

class BudgetsViewModel(
    private val budgetRepository: BudgetRepository,
    private val goalRepository: GoalRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val loading = MutableStateFlow(false)

    val state: StateFlow<BudgetsUiState> =
        combine(
            budgetRepository.observeUi(),
            goalRepository.observeUi(),
            categoryRepository.observeByType("expense"),
            loading,
        ) { budgets, goals, categories, isLoading ->
            BudgetsUiState(budgets, goals, categories, isLoading)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BudgetsUiState())

    init { refresh() }

    fun refresh() = viewModelScope.launch {
        loading.value = true
        categoryRepository.refresh()
        budgetRepository.refresh()
        goalRepository.refresh()
        loading.value = false
    }

    // Optimistic writes: Room updates instantly (no spinner), then a SILENT background sync pushes
    // the change and reconciles — so the list never blinks while the editor sheet is closing.
    fun createBudget(categoryId: String, categoryName: String?, amount: Double, interval: String, alertThreshold: Int) =
        viewModelScope.launch {
            budgetRepository.create(categoryId, categoryName, amount, interval, alertThreshold)
            budgetRepository.refresh()
        }

    fun updateBudget(id: String, amount: Double?, interval: String?, alertThreshold: Int?) =
        viewModelScope.launch {
            budgetRepository.update(id, amount, interval, alertThreshold)
            budgetRepository.refresh()
        }

    fun deleteBudget(id: String) = viewModelScope.launch {
        budgetRepository.delete(id)
        budgetRepository.refresh()
    }
}
