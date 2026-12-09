package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.SavingsRepository
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.SavingsTransactionEntity
import com.example.ui.theme.GoalPalette
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GoalTemplate(
    val title: String,
    val targetAmount: Long,
    val initialSaved: Long,
    val iconKey: String,
    val colorKey: String,
)

data class SavingsUiState(
    val goals: List<SavingsGoalEntity> = emptyList(),
    val selectedGoalId: Long? = null,
    val selectedGoal: SavingsGoalEntity? = null,
    val selectedTransactions: List<SavingsTransactionEntity> = emptyList(),
    val currencySymbol: String = "",
    val isDarkTheme: Boolean = false,
    val isLoading: Boolean = true,
) {
    val totalSaved: Long
        get() = goals.sumOf { it.savedAmount }

    val totalTarget: Long
        get() = goals.sumOf { it.targetAmount }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SavingsViewModel(
    private val repository: SavingsRepository,
) : ViewModel() {

    private val selectedGoalIdFlow = MutableStateFlow<Long?>(null)

    private val selectedTransactionsFlow = selectedGoalIdFlow.flatMapLatest { goalId ->
        if (goalId == null) {
            flowOf(emptyList())
        } else {
            repository.observeTransactions(goalId)
        }
    }

    val uiState: StateFlow<SavingsUiState> = combine(
        repository.allGoals,
        selectedGoalIdFlow,
        selectedTransactionsFlow,
        repository.currencySymbol,
        repository.isDarkTheme,
    ) { goals, selectedId, transactions, currencySymbol, isDarkTheme ->
        val resolvedSelected = selectedId?.let { id -> goals.firstOrNull { it.id == id } }
        SavingsUiState(
            goals = goals,
            selectedGoalId = resolvedSelected?.id,
            selectedGoal = resolvedSelected,
            selectedTransactions = if (resolvedSelected != null) transactions else emptyList(),
            currencySymbol = currencySymbol,
            isDarkTheme = isDarkTheme,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SavingsUiState(),
    )

    init {
        ensureDistinctGoalColors()
    }

    private fun ensureDistinctGoalColors() {
        viewModelScope.launch {
            val currentGoals = repository.allGoals.first()
            val assignedKeys = mutableSetOf<String>()
            currentGoals.forEach { goal ->
                if (goal.colorKey !in assignedKeys) {
                    assignedKeys.add(goal.colorKey)
                } else {
                    val distinctColor = GoalPalette.firstUnused(assignedKeys).key
                    assignedKeys.add(distinctColor)
                    repository.updateGoalDetails(
                        existing = goal,
                        title = goal.title,
                        targetAmount = goal.targetAmount,
                        iconKey = goal.iconKey,
                        colorKey = distinctColor,
                    )
                }
            }
        }
    }

    fun selectGoal(goalId: Long?) {
        selectedGoalIdFlow.value = goalId
    }

    fun createGoal(
        title: String,
        targetAmount: Long,
        initialSavedAmount: Long,
        iconKey: String,
        colorKey: String,
        initialDepositNote: String,
    ) {
        if (title.isBlank() || targetAmount <= 0L) return
        viewModelScope.launch {
            val usedKeys = uiState.value.goals.map { it.colorKey }
            val resolvedColorKey = if (colorKey in usedKeys && usedKeys.toSet().size < GoalPalette.entries.size) {
                GoalPalette.firstUnused(usedKeys).key
            } else {
                colorKey
            }
            repository.createGoal(
                title = title,
                targetAmount = targetAmount,
                initialSavedAmount = initialSavedAmount.coerceAtLeast(0L),
                iconKey = iconKey,
                colorKey = resolvedColorKey,
                initialDepositNote = initialDepositNote,
            )
        }
    }

    fun updateGoal(
        existing: SavingsGoalEntity,
        title: String,
        targetAmount: Long,
        iconKey: String,
        colorKey: String,
    ) {
        if (title.isBlank() || targetAmount <= 0L) return
        viewModelScope.launch {
            val otherUsedKeys = uiState.value.goals
                .filter { it.id != existing.id }
                .map { it.colorKey }
            val resolvedColorKey = if (colorKey in otherUsedKeys && otherUsedKeys.toSet().size < GoalPalette.entries.size) {
                GoalPalette.firstUnused(otherUsedKeys).key
            } else {
                colorKey
            }
            repository.updateGoalDetails(
                existing = existing,
                title = title,
                targetAmount = targetAmount,
                iconKey = iconKey,
                colorKey = resolvedColorKey,
            )
        }
    }

    fun deleteGoal(goalId: Long) {
        viewModelScope.launch {
            if (selectedGoalIdFlow.value == goalId) {
                selectedGoalIdFlow.value = null
            }
            repository.deleteGoal(goalId)
        }
    }

    fun addMoney(goalId: Long, amount: Long, note: String) {
        if (amount <= 0L) return
        viewModelScope.launch {
            repository.recordTransaction(
                goalId = goalId,
                deltaAmount = amount,
                note = note,
            )
        }
    }

    fun withdrawMoney(goalId: Long, amount: Long, note: String) {
        if (amount <= 0L) return
        viewModelScope.launch {
            repository.recordTransaction(
                goalId = goalId,
                deltaAmount = -amount,
                note = note,
            )
        }
    }

    fun deleteTransaction(transactionId: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(transactionId)
        }
    }

    fun setCurrencySymbol(symbol: String) {
        viewModelScope.launch {
            repository.setCurrencySymbol(symbol)
        }
    }

    fun toggleDarkTheme() {
        viewModelScope.launch {
            repository.setDarkTheme(!uiState.value.isDarkTheme)
        }
    }

    class Factory(
        private val repository: SavingsRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SavingsViewModel::class.java)) {
                return SavingsViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
