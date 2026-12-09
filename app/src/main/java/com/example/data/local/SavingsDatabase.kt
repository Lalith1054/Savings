package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SavingsGoalEntity::class, SavingsTransactionEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class SavingsDatabase : RoomDatabase() {
    abstract fun savingsDao(): SavingsDao

    companion object {
        @Volatile
        private var instance: SavingsDatabase? = null

        fun getInstance(context: Context): SavingsDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SavingsDatabase::class.java,
                    "savings_offline.db",
                ).build().also { instance = it }
            }
        }
    }
}
