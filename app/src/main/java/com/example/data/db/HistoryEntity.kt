package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val calcType: String,
    val date: Long = System.currentTimeMillis(),
    val title: String,
    val inputs: String, // Readable details like "Principal: ₹50,000 | Rate: 12% | Compounded Monthly"
    val outputs: String, // Readable details like "Gain: ₹12,053 | Total: ₹62,053"
    val isFavorite: Boolean = false
)
