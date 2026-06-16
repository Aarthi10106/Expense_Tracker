package com.example.expensetracker.ai.dashboard

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.local.AppDatabase
import com.example.expensetracker.data.model.Transaction
import com.example.expensetracker.ai.notifications.NotificationHelper // 🟢 Added explicit import for the helper package
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

data class DashboardUiState(
    val transactions: List<Transaction> = emptyList(),
    val totalBalance: Double = 0.0,
    val totalSpending: Double = 0.0,
    val totalIncome: Double = 0.0,
    val spendingProgress: Float = 0.0f,
    val incomeProgress: Float = 0.0f,
    val isAuthenticated: Boolean = false,
    val userName: String = ""
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).transactionDao()
    private val sharedPrefs = application.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

    // 🟢 FIXED: Moved down into the primary properties section where 'application' context is within legal scope boundary lanes
    private val notificationHelper = NotificationHelper(application)

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        // Load the saved name from device memory storage if it exists
        val savedName = sharedPrefs.getString("profile_name", "") ?: ""
        _uiState.update { it.copy(userName = savedName) }

        viewModelScope.launch {
            dao.getAllTransactions().collect { transactionList ->
                var income = 0.0
                var spending = 0.0

                transactionList.forEach { transaction ->
                    if (transaction.amount > 0) {
                        income += transaction.amount
                    } else {
                        spending += abs(transaction.amount)
                    }
                }

                val balance = income - spending

                // Calculate percentages for data representation charts
                val totalVolume = income + spending
                val spendProgress = if (totalVolume > 0) (spending / totalVolume).toFloat() else 0.0f
                val incProgress = if (totalVolume > 0) (income / totalVolume).toFloat() else 0.0f

                _uiState.update { currentState ->
                    currentState.copy(
                        transactions = transactionList,
                        totalBalance = balance,
                        totalSpending = spending,
                        totalIncome = income,
                        spendingProgress = spendProgress,
                        incomeProgress = incProgress
                    )
                }
            }
        }
    }

    fun saveProfileName(name: String) {
        sharedPrefs.edit().putString("profile_name", name.trim()).apply()
        _uiState.update { it.copy(userName = name.trim()) }
    }

    fun authenticateUser(email: String, password: String) {
        if (email.trim().lowercase() == "user@example.com" && password == "password123") {
            _uiState.update { it.copy(isAuthenticated = true) }
        }
    }

    fun addNewTransaction(transaction: Transaction) {
        viewModelScope.launch {
            dao.insertTransaction(transaction)

            // Triggering the advanced push notification framework feature execution:
            val alertPrefix = if (transaction.amount < 0) "Spent" else "Received"
            notificationHelper.sendTransactionNotification(
                title = "Wallet Action Recorded!",
                message = "$alertPrefix \$${String.format(java.util.Locale.US, "%.2f", abs(transaction.amount))} for ${transaction.title}"
            )
        }
    }
}