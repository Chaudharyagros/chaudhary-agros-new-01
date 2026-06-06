package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Advance
import com.example.data.Attendance
import com.example.data.PayrollHistory
import com.example.services.PayrollSummary
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerDetailScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val worker by viewModel.selectedWorker.collectAsState()
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    
    // Tab states
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Attendance", "Advances", "Payroll Engine", "Past History")

    if (worker == null) {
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
                            text = worker!!.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "ID: ${worker!!.workerId} • ₹${worker!!.baseSalary.toInt()} base",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = BrandGold
                            ) {
                                Text(
                                    text = "Active Month: $selectedMonth",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BrandBlue,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BrandBlue)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Horizontal scrollable Tab Row
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = BrandBlue,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = BrandGold,
                        height = 3.dp
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (selectedTab) {
                    0 -> AttendanceTab(viewModel = viewModel, workerId = worker!!.workerId, month = selectedMonth)
                    1 -> AdvancesTab(viewModel = viewModel, workerId = worker!!.workerId, month = selectedMonth)
                    2 -> PayrollEngineTab(viewModel = viewModel, workerId = worker!!.workerId, workerName = worker!!.name, month = selectedMonth)
                    3 -> PastHistoryTab(viewModel = viewModel, workerId = worker!!.workerId)
                }
            }
        }
    }
}

// TAB 1: ATTENDANCE MANAGEMENT
@Composable
fun AttendanceTab(
    viewModel: MainViewModel,
    workerId: String,
    month: String
) {
    val attendanceList by viewModel.attendanceList.collectAsState()
    
    // Parse how many days in the selected YYYY-MM
    val parts = month.split("-")
    val year = parts[0].toInt()
    val monthVal = parts[1].toInt()
    val startDate = LocalDate.of(year, monthVal, 1)
    val totalDays = startDate.lengthOfMonth()

    var selectedDay by remember { mutableIntStateOf(1) }
    
    // Current date logic helper
    val activeDateStr = String.format("%04d-%02d-%02d", year, monthVal, selectedDay)
    val activeLocal = LocalDate.of(year, monthVal, selectedDay)
    val isSunday = activeLocal.dayOfWeek == java.time.DayOfWeek.SUNDAY

    // Find if attendance exists for selected day
    val currentDayAttendance = attendanceList.find { it.date == activeDateStr }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "MONTH QUICK SELECT CALENDAR",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Day selection Grid in visual LazyColumn scroll
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Let's divide 1..totalDays into chunks of 4 for a nice grid
            val chunks = (1..totalDays).chunked(4)
            items(chunks) { rowDays ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (day in rowDays) {
                        val dateStr = String.format("%04d-%02d-%02d", year, monthVal, day)
                        val att = attendanceList.find { it.date == dateStr }
                        val currLocal = LocalDate.of(year, monthVal, day)
                        val currIsSunday = currLocal.dayOfWeek == java.time.DayOfWeek.SUNDAY

                        val isDaySelected = selectedDay == day

                        // Determine background/border colors based on status
                        val statusText = att?.status
                        val (backgroundColor, textColor) = when {
                            currIsSunday -> Pair(StatusSunday.copy(alpha = 0.12f), StatusSunday)
                            statusText == "present" -> Pair(StatusPresent.copy(alpha = 0.12f), StatusPresent)
                            statusText == "half_day" -> Pair(StatusHalfDay.copy(alpha = 0.12f), StatusHalfDay)
                            statusText == "absent" -> Pair(StatusAbsent.copy(alpha = 0.12f), StatusAbsent)
                            else -> Pair(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .clickable { selectedDay = day },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDaySelected) BrandBlue else backgroundColor
                            ),
                            border = BorderStroke(
                                width = if (isDaySelected) 0.dp else 1.dp,
                                color = if (isDaySelected) Color.Transparent else Color(0xFFE2E8F0)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Day $day",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDaySelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = when {
                                        currIsSunday -> "SUNDAY"
                                        statusText == "present" -> "PRESENT" + (if (att.otHours > 0) " +OT" else "")
                                        statusText == "half_day" -> "HALF"
                                        statusText == "absent" -> "ABSENT"
                                        else -> "UNLOGGED"
                                    },
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDaySelected) BrandGold else textColor
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bottom Attendance Logger Dialog
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Headline Day
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Date Focus: $activeDateStr",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandBlue
                        )
                        Text(
                            text = if (isSunday) "Automatic Sunday Calendar Day" else "Standard Working Day Type",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }

                    // Marked indicator
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (currentDayAttendance != null) StatusPresent.copy(alpha = 0.15f) else Color.LightGray.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = if (currentDayAttendance != null) "LOGGED RECORD" else "NOT REGISTERED",
                            color = if (currentDayAttendance != null) StatusPresent else Color.Gray,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Selector Buttons
                Text(
                    text = "SPECIFY WORK ATTENDANCE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextGreySub
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val statuses = if (isSunday) {
                        listOf("sunday", "sunday_unpaid")
                    } else {
                        listOf("present", "half_day", "absent")
                    }

                    statuses.forEach { status ->
                        val isStatusSelected = currentDayAttendance?.status == status
                        val (title, activeColor) = when (status) {
                            "present" -> Pair("PRESENT", StatusPresent)
                            "half_day" -> Pair("HALF DAY", StatusHalfDay)
                            "absent" -> Pair("ABSENT", StatusAbsent)
                            "sunday" -> Pair("PAID SUN", StatusSunday)
                            else -> Pair("UNPAID SUN", StatusUnpaidSunday)
                        }

                        Button(
                            onClick = {
                                viewModel.markWorkerAttendance(
                                    workerId = workerId,
                                    date = activeDateStr,
                                    status = status,
                                    otDepartureTime = currentDayAttendance?.otDepartureTime
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isStatusSelected) activeColor else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isStatusSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // If marked present, show Overtime OT logging sliders or quick dropdown
                if (currentDayAttendance?.status == "present") {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "OVERTIME WORK SCHEDULE (SHIFT OVER AT 18:00)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextGreySub
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    val otOptions = listOf(
                        Pair("18:00", "No Overtime"),
                        Pair("19:00", "+1 Hour (19:00)"),
                        Pair("20:00", "+2 Hours (20:00)"),
                        Pair("21:00", "+3 Hours (21:00)"),
                        Pair("22:00", "+4 Hours (22:00)")
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(otOptions) { option ->
                            val time = option.first
                            val label = option.second
                            val isTimeSelected = currentDayAttendance?.otDepartureTime == time || (time == "18:00" && currentDayAttendance?.otDepartureTime == null)
                            
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (isTimeSelected) StatusOvertime else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                                color = if (isTimeSelected) StatusOvertime.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
                                modifier = Modifier.clickable {
                                    viewModel.markWorkerAttendance(
                                        workerId = workerId,
                                        date = activeDateStr,
                                        status = "present",
                                        otDepartureTime = if (time == "18:00") null else time
                                    )
                                }
                            ) {
                                Text(
                                    text = label,
                                    color = if (isTimeSelected) StatusOvertime else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// TAB 2: SALARY ADVANCES LOGS
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancesTab(
    viewModel: MainViewModel,
    workerId: String,
    month: String
) {
    val advancesList by viewModel.advancesList.collectAsState()

    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Form Section to Add Advance
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "REGISTER SALARY ADVANCE (₹)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandBlue
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Amount (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note / Purpose") },
                        singleLine = true,
                        modifier = Modifier.weight(1.5f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val amountVal = amount.toDoubleOrNull()
                        if (amountVal == null || amountVal <= 0 || note.isBlank()) {
                            errorMessage = "Supply constructive amounts and note reasons."
                        } else {
                            errorMessage = null
                            viewModel.addAdvance(workerId, amountVal, note)
                            amount = ""
                            note = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Log", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ADD ADVANCE TO DEBITS")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "DEBTS REGISTRATION LIST ($month)",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (advancesList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.Paid, "No debits", tint = Color.LightGray, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No outstanding advances registered this month", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(advancesList, key = { it.id }) { adv ->
                    AdvanceItemRow(
                        advance = adv,
                        onCheckedChange = { viewModel.toggleAdvancePaid(adv.id, it) },
                        onDelete = { viewModel.deleteAdvance(adv.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun AdvanceItemRow(
    advance: Advance,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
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
            Checkbox(
                checked = advance.isPaid,
                onCheckedChange = { onCheckedChange(it) }
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "₹${advance.amount.toInt()}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (advance.isPaid) Color.Gray else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${advance.note} • ${advance.date}",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(4.dp),
                color = if (advance.isPaid) StatusPresent.copy(alpha = 0.12f) else StatusHalfDay.copy(alpha = 0.12f)
            ) {
                Text(
                    text = if (advance.isPaid) "CLEARED" else "ACTIVE DEBT",
                    color = if (advance.isPaid) StatusPresent else StatusHalfDay,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.LightGray, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// TAB 3: PAYROLL ENGINE REPORT
@Composable
fun PayrollEngineTab(
    viewModel: MainViewModel,
    workerId: String,
    workerName: String,
    month: String
) {
    val calculatedPayroll by viewModel.calculatedPayroll.collectAsState()
    val context = LocalContext.current

    if (calculatedPayroll == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val summary = calculatedPayroll!!

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Net salary highlight panel
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = BrandBlue),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            brush = Brush.verticalGradient(listOf(BrandBlue, Color(0xFF0D253D)))
                        )
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "CALCULATED NET SALARY TO PAY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandGold,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "₹${summary.netSalary.toInt()}",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Base Rate: ₹${summary.baseSalary.toInt()} | Daily: ₹${summary.dailyRate.toInt()}/day",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }

        item {
            // Attendance summary statistics grid
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "WORK METRICS VERIFICATION SUMMARY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        letterSpacing = 0.5.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricItem(title = "Present Logs", value = "${summary.totalPresentDays} Days", modifier = Modifier.weight(1f))
                        MetricItem(title = "Half Days", value = "${summary.totalHalfDays} Days", modifier = Modifier.weight(1f))
                        MetricItem(title = "Absent Days", value = "${summary.totalAbsentDays} Days", modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricItem(title = "Paid Sundays", value = "${summary.paidSundays} Days", modifier = Modifier.weight(1f))
                        MetricItem(title = "Unpaid Sundays", value = "${summary.unpaidSundays} Days", modifier = Modifier.weight(1f))
                        MetricItem(title = "Total OT Hours", value = "${summary.totalOtHours} Hours", modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            // Sunday Sandwich rule visual breakdown sheet
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Rule, contentDescription = "Rules", tint = BrandBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SUNDAY SANCTIONS SUMMARY",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandBlue
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (summary.totalAbsentDays >= 5) {
                        Text(
                            text = "⚠️ RULE B ACTIVE: Worker accumulated >= 5 absents this month. All ${summary.totalSundays} Sundays have been forfeited and deducted as unpaid.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = StatusAbsent
                        )
                    } else if (summary.unpaidSundays > 0) {
                        Text(
                            text = "ℹ️ Sandwich Rule A applied: ${summary.unpaidSundays} Sunday(s) marked unpaid due to absenteeism on the subsequently following Monday.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = StatusHalfDay
                        )
                    } else {
                        Text(
                            text = "✅ Worker conforms fully to schedules. No Sunday sandwich sanctions or forfeitures triggered this month.",
                            fontSize = 11.sp,
                            color = StatusPresent,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        item {
            // Detailed debit / credit additions and subtractions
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
                    Text(
                        text = "DETAILED PAY CALCULATOR SHEET",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    CalculationLine(label = "Base Monthly Scale", value = "+ ₹${summary.baseSalary.toInt()}")
                    CalculationLine(label = "Earned Working Days Salary", value = "+ ₹${summary.earnedSalary.toInt()}")
                    CalculationLine(label = "Overtime Pay (${summary.totalOtHours}h logged)", value = "+ ₹${summary.otAmount.toInt()}", valueColor = StatusPresent)
                    CalculationLine(label = "Advances Deductions (Debit Checked)", value = "- ₹${summary.totalAdvance.toInt()}", valueColor = StatusAbsent)
                    CalculationLine(label = "Sunday Forfeitures Deductions", value = "- ₹${summary.sundayDeductions.toInt()}", valueColor = StatusAbsent)
                    
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    CalculationLine(label = "FINAL REMITTANCE NET", value = "₹${summary.netSalary.toInt()}", bold = true, valueColor = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            // Action button bar (Pay & Export)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        sharePayrollTextReport(context, workerName, workerId, month, summary)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SHARE REPORT", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        viewModel.finalizeAndPayPayroll(workerId, workerName, month)
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .height(52.dp)
                        .testTag("pay_and_reconcile_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) {
                    Icon(imageVector = Icons.Default.Payments, contentDescription = "Pay", tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("RECONCILE & PAY", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

fun sharePayrollTextReport(
    context: Context,
    workerName: String,
    workerId: String,
    month: String,
    summary: PayrollSummary
) {
    val report = """
        ======= CHAUDHARY AGROS PAYROLL RECEIPT =======
        Worker Name : $workerName
        Worker ID   : $workerId
        Month Cycle : $month
        ----------------------------------------------
        Base Salary Scale : ₹${summary.baseSalary.toInt()}
        Daily Rate Value   : ₹${summary.dailyRate.toInt()}/day
        ----------------------------------------------
        Present Days Logged: ${summary.totalPresentDays} days
        Half Days Logged   : ${summary.totalHalfDays} days
        Absent Days Logged : ${summary.totalAbsentDays} days
        Paid Sundays Count : ${summary.paidSundays} days
        Unpaid Sundays Count: ${summary.unpaidSundays} days
        ----------------------------------------------
        Earned Days Salary : ₹${summary.earnedSalary.toInt()}
        Overtime hours     : ${summary.totalOtHours} hours
        Overtime Pay (1x)  : ₹${summary.otAmount.toInt()}
        Advances Deductible: ₹${summary.totalAdvance.toInt()}
        Sunday Deductions  : ₹${summary.sundayDeductions.toInt()}
        ----------------------------------------------
        NET REMITTANCE DUE : ₹${summary.netSalary.toInt()}
        ==============================================
        Chaudhary Agros Operations System Ledger.
    """.trimIndent()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Chaudhary Agros Reconciled Payroll Summary")
        putExtra(Intent.EXTRA_TEXT, report)
    }
    context.startActivity(Intent.createChooser(intent, "Export Report Ledger"))
}

@Composable
fun MetricItem(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 9.sp, color = Color.Gray, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun CalculationLine(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = if (bold) 13.sp else 12.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = if (bold) MaterialTheme.colorScheme.primary else Color.Gray
        )

        Text(
            text = value,
            fontSize = if (bold) 14.sp else 12.sp,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.Bold,
            color = valueColor
        )
    }
}

// TAB 4: HISTORY LOGS LIST
@Composable
fun PastHistoryTab(
    viewModel: MainViewModel,
    workerId: String
) {
    val histories by viewModel.payrollHistoryList.collectAsState()

    if (histories.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Outlined.History, "No records", tint = Color.LightGray, modifier = Modifier.size(54.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("No past months payroll settlements logged yet for this worker.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(histories, key = { it.docId }) { history ->
                HistoryRecordCard(history = history)
            }
        }
    }
}

@Composable
fun HistoryRecordCard(history: PayrollHistory) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Settlement Month: ${history.month}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandBlue
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = StatusPresent.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "PAID & CLOSED",
                        color = StatusPresent,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            CalculationLine(label = "Settled Net Salary Out", value = "₹${history.netSalary.toInt()}", bold = true, valueColor = MaterialTheme.colorScheme.onSurface)
            
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Present: ${history.totalPresentDays}d", fontSize = 10.sp, color = Color.Gray)
                Text("Half: ${history.totalHalfDays}d", fontSize = 10.sp, color = Color.Gray)
                Text("Absent: ${history.totalAbsentDays}d", fontSize = 10.sp, color = Color.Gray)
                Text("OT: ${history.totalOtHours}h", fontSize = 10.sp, color = Color.Gray)
            }
        }
    }
}
