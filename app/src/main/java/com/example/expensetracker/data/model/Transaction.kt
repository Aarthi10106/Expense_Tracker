package com.example.expensetracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val timeAndDate: String, // e.g., "Today • 2:45 PM"
    val amount: Double,      // Negative for expenses (e.g., -129.00), positive for income
    val type: String,         // "EXPENSE" or "INCOME"
    val category: String      // "SHOPPING", "FOOD", "TRANSPORT", etc.
)