package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budget_transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<BudgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: BudgetEntity)

    @Delete
    suspend fun delete(transaction: BudgetEntity)

    @Query("DELETE FROM budget_transactions WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM budget_transactions")
    suspend fun clearAll()
}
