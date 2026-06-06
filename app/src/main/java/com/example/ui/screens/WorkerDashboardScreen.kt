package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MoneyOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerDashboardScreen(
    viewModel: MainViewModel,
    onLogout: () -> Unit
) {
    val activeUser by viewModel.currentUser.collectAsState()
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val attendanceList by viewModel.attendanceList.collectAsState()
    val advancesList by viewModel.advancesList.collectAsState()
    val payrollSummary by viewModel.calculatedPayroll.collectAsState()
    val payrollHistories by viewModel.payrollHistoryList.collectAsState()

    if (activeUser == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "CHAUDHARY AGROS",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = BrandGold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Worker Portal • ${activeUser!!.name} (${activeUser!!.workerId})",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                actions = {
                    val themeMode by viewModel.themeMode.collectAsState()
                    IconButton(
                        onClick = {
                            val nextMode = when (themeMode) {
                                "light" -> "dark"
                                "dark" -> "system"
                                else -> "light"
                            }
                            viewModel.setThemeMode(nextMode)
                        }
                    ) {
                        val icon = when (themeMode) {
                            "light" -> Icons.Default.LightMode
                            "dark" -> Icons.Default.DarkMode
                            else -> Icons.Default.SettingsBrightness
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = "Toggle theme mode",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Log out",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BrandBlue,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Welcome Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = BrandBlue),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                brush = Brush.verticalGradient(listOf(BrandBlue, Color(0xFF0F2C4A)))
                            )
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(BrandGold.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, "Worker", tint = BrandGold, modifier = Modifier.size(24.dp))
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = "Namaste, ${activeUser!!.name}",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Check your attendance schedules, advances, and pay stub logs.",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            // Month Selector Pill Row
            item {
                MonthSelectorRow(
                    selectedMonth = selectedMonth,
                    onMonthSelected = { viewModel.selectedMonth.value = it }
                )
            }

            // Live Attendance statistics summary read-only sheet
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Event, contentDescription = "Schedules", tint = BrandBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "YOUR SCHEDULING STATS ($selectedMonth)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (payrollSummary != null) {
                            val summary = payrollSummary!!
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MetricItem(title = "Present Day Logs", value = "${summary.totalPresentDays} Days", modifier = Modifier.weight(1f))
                                MetricItem(title = "Half Day Logs", value = "${summary.totalHalfDays} Days", modifier = Modifier.weight(1f))
                                MetricItem(title = "Absent Schedules", value = "${summary.totalAbsentDays} Days", modifier = Modifier.weight(1f))
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MetricItem(title = "Paid Sundays", value = "${summary.paidSundays} Days", modifier = Modifier.weight(1f))
                                MetricItem(title = "Unpaid Sundays", value = "${summary.unpaidSundays} Days", modifier = Modifier.weight(1f))
                                MetricItem(title = "Accumulated OT", value = "${summary.totalOtHours} Hours", modifier = Modifier.weight(1f))
                            }
                        } else {
                            Text("No summary statistics calculated. Mark schedules first.", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }

            // Live estimated salary statement
            item {
                if (payrollSummary != null) {
                    val summary = payrollSummary!!
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Payments, contentDescription = "Estimated payslip", tint = BrandGold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ESTIMATED PAYSLIP STATEMENT",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            CalculationLine(label = "Base Month Scale", value = "₹${summary.baseSalary.toInt()}")
                            CalculationLine(label = "Earned Work Days Pay", value = "+ ₹${summary.earnedSalary.toInt()}")
                            CalculationLine(label = "Overtime Earnings", value = "+ ₹${summary.otAmount.toInt()}", valueColor = StatusPresent)
                            CalculationLine(label = "Outstanding Active Debits", value = "- ₹${summary.totalAdvance.toInt()}", valueColor = StatusAbsent)
                            
                            HorizontalDivider(color = Color(0xFFF1F5F9))

                            CalculationLine(
                                label = "CALCULATED REMITTANCE ESTIMATE",
                                value = "₹${summary.netSalary.toInt()}",
                                bold = true,
                                valueColor = BrandBlue
                            )
                        }
                    }
                }
            }

            // Salary Advances tab read-only logs
            item {
                Text(
                    text = "YOUR ACTIVE ADVANCES",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (advancesList.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(imageVector = Icons.Outlined.MoneyOff, contentDescription = "None", tint = Color.LightGray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("No outstanding advances registered this month", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(advancesList, key = { it.id }) { adv ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.Payments, contentDescription = "Advance", tint = BrandGold, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("₹${adv.amount.toInt()}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp)
                                Text("${adv.note} • ${adv.date}", color = Color.Gray, fontSize = 10.sp)
                            }
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (adv.isPaid) StatusPresent.copy(alpha = 0.12f) else StatusHalfDay.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = if (adv.isPaid) "CLEARED" else "ACTIVE DEBT",
                                    color = if (adv.isPaid) StatusPresent else StatusHalfDay,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Past history settled months
            item {
                Text(
                    text = "SETTLED SLIPS RECORD HISTORY",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (payrollHistories.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(imageVector = Icons.Outlined.History, contentDescription = "None", tint = Color.LightGray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("No past monthly payroll settlements closed yet", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(payrollHistories, key = { it.docId }) { history ->
                    HistoryRecordCard(history = history)
                }
            }
        }
    }
}
