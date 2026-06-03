package com.example.data.repository

import com.example.data.db.BudgetDao
import com.example.data.db.BudgetEntity
import com.example.data.db.HistoryDao
import com.example.data.db.HistoryEntity
import kotlinx.coroutines.flow.Flow

class FinanceRepository(
    private val historyDao: HistoryDao,
    private val budgetDao: BudgetDao
) {
    val allHistory: Flow<List<HistoryEntity>> = historyDao.getAllHistory()
    val favorites: Flow<List<HistoryEntity>> = historyDao.getFavorites()

    suspend fun insertHistory(history: HistoryEntity) {
        historyDao.insert(history)
    }

    suspend fun updateHistory(history: HistoryEntity) {
        historyDao.update(history)
    }

    suspend fun deleteHistory(history: HistoryEntity) {
        historyDao.delete(history)
    }

    suspend fun deleteHistoryById(id: Int) {
        historyDao.deleteById(id)
    }

    val allTransactions: Flow<List<BudgetEntity>> = budgetDao.getAllTransactions()

    suspend fun insertTransaction(transaction: BudgetEntity) {
        budgetDao.insert(transaction)
    }

    suspend fun deleteTransaction(transaction: BudgetEntity) {
        budgetDao.delete(transaction)
    }

    suspend fun deleteTransactionById(id: Int) {
        budgetDao.deleteById(id)
    }

    suspend fun clearAllTransactions() {
        budgetDao.clearAll()
    }
}
