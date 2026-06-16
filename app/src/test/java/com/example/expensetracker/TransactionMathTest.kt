package com.example.expensetracker

import com.example.expensetracker.ai.dashboard.DashboardViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionMathTest {

    @Test
    fun appAuthentication_flowVerification_isSecure() {
        val viewModel = DashboardViewModel()

        // 1. Initial State: App must be securely locked down
        assertFalse(viewModel.uiState.value.isAuthenticated)

        // 2. Action: Simulating entering an incorrect security pin entry code
        viewModel.authenticateUser("9999")
        assertFalse(viewModel.uiState.value.isAuthenticated)

        // 3. Action: Entering the correct pass key sequence
        viewModel.authenticateUser("1234")

        // 4. Verification Assertion: The app state pipeline correctly unlocks the user views
        assertTrue(viewModel.uiState.value.isAuthenticated)
    }
}