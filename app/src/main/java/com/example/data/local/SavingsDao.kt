package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingsDao {
    @Query("SELECT * FROM savings_goals ORDER BY createdAt ASC")
    fun observeAllGoals(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals WHERE id = :goalId")
    fun observeGoalById(goalId: Long): Flow<SavingsGoalEntity?>

    @Query("SELECT * FROM savings_goals WHERE id = :goalId")
    suspend fun getGoalById(goalId: Long): SavingsGoalEntity?

    @Query("SELECT * FROM savings_transactions WHERE goalId = :goalId ORDER BY timestamp DESC")
    fun observeTransactionsForGoal(goalId: Long): Flow<List<SavingsTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: SavingsGoalEntity): Long

    @Update
    suspend fun updateGoal(goal: SavingsGoalEntity)

    @Query("DELETE FROM savings_goals WHERE id = :goalId")
    suspend fun deleteGoalById(goalId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: SavingsTransactionEntity): Long

    @Query("DELETE FROM savings_transactions WHERE id = :transactionId")
    suspend fun deleteTransactionById(transactionId: Long)

    @Query("SELECT * FROM savings_transactions WHERE id = :transactionId")
    suspend fun getTransactionById(transactionId: Long): SavingsTransactionEntity?

    @Transaction
    suspend fun createGoalWithInitialDeposit(
        goal: SavingsGoalEntity,
        initialDepositNote: String,
    ): Long {
        val insertedId = insertGoal(goal)
        if (goal.savedAmount > 0L) {
            insertTransaction(
                SavingsTransactionEntity(
                    goalId = insertedId,
                    deltaAmount = goal.savedAmount,
                    note = initialDepositNote,
                    timestamp = goal.createdAt,
                ),
            )
        }
        return insertedId
    }

    @Transaction
    suspend fun recordTransactionAndUpdateGoal(
        goalId: Long,
        deltaAmount: Long,
        note: String,
    ) {
        val goal = getGoalById(goalId) ?: return
        val newSaved = (goal.savedAmount + deltaAmount).coerceAtLeast(0L)
        val actualDelta = newSaved - goal.savedAmount
        if (actualDelta == 0L) return
        val now = System.currentTimeMillis()
        insertTransaction(
            SavingsTransactionEntity(
                goalId = goalId,
                deltaAmount = actualDelta,
                note = note.trim(),
                timestamp = now,
            ),
        )
        updateGoal(
            goal.copy(
                savedAmount = newSaved,
                updatedAt = now,
            ),
        )
    }

    @Transaction
    suspend fun removeTransactionAndRecalculate(transactionId: Long) {
        val tx = getTransactionById(transactionId) ?: return
        val goal = getGoalById(tx.goalId) ?: return
        val updatedSaved = (goal.savedAmount - tx.deltaAmount).coerceAtLeast(0L)
        deleteTransactionById(transactionId)
        updateGoal(
            goal.copy(
                savedAmount = updatedSaved,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }
}
