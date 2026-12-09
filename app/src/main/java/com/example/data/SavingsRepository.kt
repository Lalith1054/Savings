package com.example.data

import com.example.data.local.PreferencesRepository
import com.example.data.local.SavingsDao
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.SavingsTransactionEntity
import kotlinx.coroutines.flow.Flow

class SavingsRepository(
    private val dao: SavingsDao,
    private val preferencesRepository: PreferencesRepository,
) {
    val allGoals: Flow<List<SavingsGoalEntity>> = dao.observeAllGoals()

    val currencySymbol: Flow<String> = preferencesRepository.currencySymbol

    val isDarkTheme: Flow<Boolean> = preferencesRepository.isDarkTheme

    fun observeGoal(goalId: Long): Flow<SavingsGoalEntity?> = dao.observeGoalById(goalId)

    fun observeTransactions(goalId: Long): Flow<List<SavingsTransactionEntity>> =
        dao.observeTransactionsForGoal(goalId)

    suspend fun createGoal(
        title: String,
        targetAmount: Long,
        initialSavedAmount: Long,
        iconKey: String,
        colorKey: String,
        initialDepositNote: String,
    ): Long {
        val now = System.currentTimeMillis()
        val entity = SavingsGoalEntity(
            title = title.trim(),
            targetAmount = targetAmount.coerceAtLeast(1L),
            savedAmount = initialSavedAmount.coerceAtLeast(0L),
            iconKey = iconKey,
            colorKey = colorKey,
            createdAt = now,
            updatedAt = now,
        )
        return dao.createGoalWithInitialDeposit(entity, initialDepositNote)
    }

    suspend fun updateGoalDetails(
        existing: SavingsGoalEntity,
        title: String,
        targetAmount: Long,
        iconKey: String,
        colorKey: String,
    ) {
        dao.updateGoal(
            existing.copy(
                title = title.trim(),
                targetAmount = targetAmount.coerceAtLeast(1L),
                iconKey = iconKey,
                colorKey = colorKey,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteGoal(goalId: Long) {
        dao.deleteGoalById(goalId)
    }

    suspend fun recordTransaction(
        goalId: Long,
        deltaAmount: Long,
        note: String,
    ) {
        dao.recordTransactionAndUpdateGoal(
            goalId = goalId,
            deltaAmount = deltaAmount,
            note = note,
        )
    }

    suspend fun deleteTransaction(transactionId: Long) {
        dao.removeTransactionAndRecalculate(transactionId)
    }

    suspend fun setCurrencySymbol(symbol: String) {
        preferencesRepository.setCurrencySymbol(symbol)
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        preferencesRepository.setDarkTheme(enabled)
    }
}
