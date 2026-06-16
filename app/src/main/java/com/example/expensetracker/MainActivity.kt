package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.ai.addexpense.AddTransactionScreen
import com.example.expensetracker.ai.dashboard.DashboardScreen
import com.example.expensetracker.ai.dashboard.DashboardViewModel
import com.example.expensetracker.ai.theme.PurpleMain

class MainActivity : ComponentActivity() {

    private val dashboardViewModel: DashboardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFFDFBFF)
                ) {
                    val uiState by dashboardViewModel.uiState.collectAsState()
                    var currentTab by remember { mutableStateOf("home") }

                    if (!uiState.isAuthenticated) {
                        // 1. Secure Authentication Login Panel Gateway
                        var emailInput by remember { mutableStateOf("") }
                        var passwordInput by remember { mutableStateOf("") }
                        var errorMessage by remember { mutableStateOf("") }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(28.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Welcome Back", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C1B1F))
                            Text("Login to access your Expense Tracker", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp, bottom = 32.dp))

                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = { emailInput = it; errorMessage = "" },
                                label = { Text("Email Address") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedTextField(
                                value = passwordInput,
                                onValueChange = { passwordInput = it; errorMessage = "" },
                                label = { Text("Password") },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            if (errorMessage.isNotEmpty()) {
                                Text(errorMessage, color = Color.Red, fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
                            }
                            Spacer(modifier = Modifier.height(28.dp))

                            Button(
                                onClick = {
                                    if (emailInput.trim().lowercase() == "user@example.com" && passwordInput == "password123") {
                                        dashboardViewModel.authenticateUser(emailInput, passwordInput)
                                    } else {
                                        errorMessage = "Invalid email or password combo."
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PurpleMain)
                            ) {
                                Text("Sign In", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else if (uiState.userName.isEmpty()) {
                        // 2. Personalize Name Collection Gateway Screen Layout
                        var typedName by remember { mutableStateOf("") }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("What's your name?", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            Text("We will customize your tracking layout screen", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(top = 6.dp, bottom = 28.dp))

                            OutlinedTextField(
                                value = typedName,
                                onValueChange = { typedName = it },
                                label = { Text("Enter Your Name") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    if (typedName.isNotBlank()) {
                                        dashboardViewModel.saveProfileName(typedName)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                enabled = typedName.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = PurpleMain)
                            ) {
                                Text("Get Started", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    } else {
                        // 3. Main Application Dashboard Base Layout Context
                        Scaffold(
                            bottomBar = {
                                CustomBottomNavBar(
                                    selectedTab = currentTab,
                                    onTabSelected = { selectedTargetTab -> currentTab = selectedTargetTab }
                                )
                            }
                        ) { innerPadding ->
                            // 🟢 REMOVED statusBarsPadding() here to let layouts slide to the top
                            Box(
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .fillMaxSize()
                            ) {
                                when (currentTab) {
                                    "home" -> DashboardScreen(
                                        viewModel = dashboardViewModel,
                                        onAddExpenseClick = { currentTab = "add_expense" }
                                    )
                                    "analytics" -> AnalyticsScreen(
                                        viewModel = dashboardViewModel
                                    )
                                    "add_expense" -> AddTransactionScreen(
                                        viewModel = dashboardViewModel,
                                        onBackClick = { currentTab = "home" }
                                    )
                                    "profile" -> ProfileScreen(
                                        viewModel = dashboardViewModel
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}