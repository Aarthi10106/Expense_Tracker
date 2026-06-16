package com.example.expensetracker

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.ai.dashboard.DashboardViewModel
import com.example.expensetracker.ai.theme.PurpleMain
import com.example.expensetracker.ai.theme.TextGray
import java.util.Locale

@Composable
fun CustomBottomNavBar(selectedTab: String, onTabSelected: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavItem(label = "Home", icon = Icons.Default.Home, target = "home", selectedTab = selectedTab, onClick = onTabSelected)
        BottomNavItem(label = "Analytics", icon = Icons.Default.Menu, target = "analytics", selectedTab = selectedTab, onClick = onTabSelected)
        BottomNavItem(label = "Add", icon = Icons.Default.AddCircle, target = "add_expense", selectedTab = selectedTab, onClick = onTabSelected)
        BottomNavItem(label = "Profile", icon = Icons.Default.AccountCircle, target = "profile", selectedTab = selectedTab, onClick = onTabSelected)
    }
}

@Composable
fun BottomNavItem(label: String, icon: ImageVector, target: String, selectedTab: String, onClick: (String) -> Unit) {
    val isSelected = selectedTab == target
    val tintColor = if (isSelected) PurpleMain else TextGray

    Column(
        modifier = Modifier
            .clickable { onClick(target) }
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tintColor, modifier = Modifier.size(26.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, color = tintColor, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
fun AnalyticsScreen(viewModel: DashboardViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 🟢 FIXED TOP PADDING ALIGNMENT MATCH
        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            Row(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text(text = "Financial Analytics", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Text(text = "Visualizing your budget ring distribution", fontSize = 14.sp, color = Color.Gray)
                }
            }
        }

        // PREMIUM ACCENT DONUT RING GRAPH CANVAS
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Cash Flow Distribution", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(24.dp))

                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
                        Canvas(modifier = Modifier.size(180.dp)) {
                            val strokeWidth = 18.dp.toPx()

                            if (uiState.totalIncome == 0.0 && uiState.totalSpending == 0.0) {
                                drawArc(color = Color(0xFFE5E7EB), startAngle = 0f, sweepAngle = 360f, useCenter = false, style = Stroke(width = strokeWidth))
                            } else {
                                val incomeSweep = uiState.incomeProgress * 360f
                                val spendingSweep = uiState.spendingProgress * 360f

                                // Green Income Segment Arc
                                drawArc(color = Color(0xFF388E3C), startAngle = -90f, sweepAngle = incomeSweep, useCenter = false, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                                // Red Expense Segment Arc
                                drawArc(color = Color(0xFFD32F2F), startAngle = -90f + incomeSweep, sweepAngle = spendingSweep, useCenter = false, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "Net Status", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                            Text(text = "$${String.format(Locale.US, "%.2f", uiState.totalBalance)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Chart Legend Palette
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFF388E3C)))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Income (${String.format(Locale.US, "%.0f", uiState.incomeProgress * 100)}%)", fontSize = 13.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFFD32F2F)))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Expenses (${String.format(Locale.US, "%.0f", uiState.spendingProgress * 100)}%)", fontSize = 13.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        // Summary Statistics Cards Split Grid Row Component
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE6F4EA))) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Total Income", fontSize = 12.sp, color = Color(0xFF2E7D32))
                        Text("$${String.format(Locale.US, "%.2f", uiState.totalIncome)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), modifier = Modifier.padding(top = 4.dp))
                    }
                }
                Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEAE6))) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Total Outflow", fontSize = 12.sp, color = Color(0xFFC62828))
                        Text("$${String.format(Locale.US, "%.2f", uiState.totalSpending)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB71C1C), modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(viewModel: DashboardViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 🟢 FIXED TOP PADDING ALIGNMENT MATCH
        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_background),
                    contentDescription = "User Avatar Profile",
                    modifier = Modifier.size(90.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = uiState.userName, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Text(text = "user@example.com", fontSize = 14.sp, color = Color.Gray)
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }

        item {
            Text(text = "General Preferences", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.padding(bottom = 4.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA))
            ) {
                Column {
                    ProfileOptionRow(icon = Icons.Default.Settings, title = "Account Configuration Details")
                    ProfileOptionRow(icon = Icons.Default.Notifications, title = "Push Alert Notifications")
                    ProfileOptionRow(icon = Icons.Default.Lock, title = "App Lock Security PIN")
                }
            }
        }
    }
}

@Composable
fun ProfileOptionRow(icon: ImageVector, title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = title, tint = PurpleMain, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(14.dp))
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.Black)
        }
        Icon(imageVector = Icons.Default.KeyboardArrowRight, contentDescription = "Open", tint = Color.LightGray)
    }
}