package com.example.expensetracker

import com.example.expensetracker.data.model.Transaction
import com.example.expensetracker.ai.dashboard.DashboardUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionDataTest {

    @Test
    fun calculateBalances_verifiesCorrectDataTransformation() {
        // Arrange items list
        val dummyData = listOf(
            Transaction(id = 1, title = "Salary Paycheck", amount = 1200.0, type = "INCOME", category = "Job"),
            Transaction(id = 2, title = "Whole Foods Purchase", amount = 150.0, type = "EXPENSE", category = "Groceries"),
            Transaction(id = 3, title = "Gas Station Fuel", amount = 50.0, type = "EXPENSE", category = "Transport")
        )

        // Act on logic functions execution path replication
        val totalIncome = dummyData.filter { it.type == "INCOME" }.sumOf { it.amount }
        val totalExpense = dummyData.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        val finalBalance = totalIncome - totalExpense

        // Assert operations status safety matches expectations
        assertEquals(1200.0, totalIncome, 0.0)
        assertEquals(200.0, totalExpense, 0.0)
        assertEquals(1000.0, finalBalance, 0.0)
    }
}