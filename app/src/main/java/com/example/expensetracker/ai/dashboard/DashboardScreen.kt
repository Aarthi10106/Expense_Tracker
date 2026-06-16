package com.example.expensetracker.ai.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.R
import com.example.expensetracker.ai.theme.PurpleMain
import com.example.expensetracker.data.model.Transaction
import java.util.Locale

@Composable
fun DashboardScreen(viewModel: DashboardViewModel, onAddExpenseClick: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddExpenseClick,
                containerColor = PurpleMain,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Expense", tint = Color.White)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 🟢 REMOVED THE TOP SPACER ITEM TO ABOLISH THE TOP GAP रियल-टाइम में!

            // User Profile Row Greeting Header Component
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Welcome back 👋", fontSize = 14.sp, color = Color.Gray)
                        Text(
                            text = uiState.userName.ifEmpty { "User" },
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_background),
                        contentDescription = "Profile Picture",
                        modifier = Modifier.size(45.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            // Financial Summary Card Balance Display Node
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = PurpleMain)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(text = "Total Balance", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$${String.format(Locale.US, "%.2f", uiState.totalBalance)}",
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(text = "Income", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                                Text(text = "$${String.format(Locale.US, "%.2f", uiState.totalIncome)}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "Expenses", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                                Text(text = "$${String.format(Locale.US, "%.2f", uiState.totalSpending)}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Recent Transactions",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Empty Database Check State Loop Layout
            if (uiState.transactions.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                        Text("No data entries recorded yet.", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            } else {
                items(uiState.transactions) { transaction ->
                    ActivityItem(transaction)
                }
            }
        }
    }
}

@Composable
fun ActivityItem(transaction: Transaction) {
    val isExpense = transaction.amount < 0
    val amountColor = if (isExpense) Color(0xFFD32F2F) else Color(0xFF388E3C)
    val prefix = if (isExpense) "-" else "+"
    val displayAmount = abs(transaction.amount)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF8F9FA), shape = RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(if (isExpense) Color(0xFFFFEAE6) else Color(0xFFE6F4EA), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = transaction.category.take(1).uppercase(Locale.ROOT),
                    fontWeight = FontWeight.Bold,
                    color = amountColor
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = transaction.title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color.Black)
                Text(text = transaction.timeAndDate, fontSize = 12.sp, color = Color.Gray)
            }
        }

        Text(
            text = "$prefix$${String.format(Locale.US, "%.2f", displayAmount)}",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = amountColor
        )
    }
}

private fun abs(value: Double): Double = if (value < 0) -value else value