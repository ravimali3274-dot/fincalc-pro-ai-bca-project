package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budget_transactions")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "INCOME" or "EXPENSE"
    val category: String, // e.g. "Salary", "Investment", "Rent", "Food", "Transport"
    val amount: Double,
    val date: Long = System.currentTimeMillis(),
    val notes: String = ""
)
