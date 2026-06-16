package com.example.expensetracker.ai.addexpense

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.ai.dashboard.DashboardViewModel
import com.example.expensetracker.ai.theme.PurpleMain
import com.example.expensetracker.data.model.Transaction
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun AddTransactionScreen(viewModel: DashboardViewModel, onBackClick: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var isExpense by remember { mutableStateOf(true) }
    var category by remember { mutableStateOf("SHOPPING") }

    val categories = listOf("SHOPPING", "FOOD", "TRANSPORT", "SALARY", "OTHERS")

    Scaffold(
        topBar = {
            // Replaced experimental TopAppBar with a standard Row to guarantee 100% stable builds
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.Black
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Add Transaction",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                // 🟢 THIS LINE MAKES THE PAGE SCROLLABLE
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Transaction Type Selector Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { isExpense = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isExpense) Color(0xFFFFEAE6) else Color(0xFFF0F2F5)
                    )
                ) {
                    Text("Expense", color = if (isExpense) Color.Red else Color.Gray, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { isExpense = false },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isExpense) Color(0xFFE6F4EA) else Color(0xFFF0F2F5)
                    )
                ) {
                    Text("Income", color = if (!isExpense) Color(0xFF0F7A50) else Color.Gray, fontWeight = FontWeight.Bold)
                }
            }

            // 2. Title Text Input Field
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Transaction Title (e.g., Nike Shoes)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // 3. Amount Text Input Field
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount ($)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // 4. Category Row Selection Header
            Text("Select Category", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.take(4).forEach { cat ->
                    val isSelected = category == cat
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isSelected) PurpleMain else Color(0xFFF0F2F5),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { category = cat }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat,
                            color = if (isSelected) Color.White else Color.DarkGray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // 5. Database Save Action Execution Button
            Button(
                onClick = {
                    val parsedAmount = amount.toDoubleOrNull() ?: 0.0
                    val finalAmount = if (isExpense) -parsedAmount else parsedAmount
                    val currentTime = SimpleDateFormat("dd MMM • h:mm a", Locale.getDefault()).format(Date())

                    if (title.isNotEmpty() && parsedAmount > 0) {
                        viewModel.addNewTransaction(
                            Transaction(
                                title = title,
                                timeAndDate = currentTime,
                                amount = finalAmount,
                                type = if (isExpense) "EXPENSE" else "INCOME",
                                category = category
                            )
                        )
                        onBackClick()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PurpleMain)
            ) {
                Text("Save Transaction", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}