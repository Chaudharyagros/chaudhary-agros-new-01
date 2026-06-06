package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.services.PayrollEngine
import com.example.services.PayrollSummary
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    val repository = WorkerRepository(
        database.userDao(),
        database.attendanceDao(),
        database.advanceDao(),
        database.payrollDao()
    )
    val sessionManager = SessionManager(application)

    val themeMode: StateFlow<String> = sessionManager.themeMode
    fun setThemeMode(mode: String) {
        sessionManager.setThemeMode(mode)
    }

    // Logged in session flow
    val currentUser: StateFlow<ActiveUser?> = sessionManager.currentUser

    // Selected state
    val selectedMonth = MutableStateFlow("2026-06") // Default matches metadata date (June 2026)
    val selectedWorker = MutableStateFlow<User?>(null)
    val searchQuery = MutableStateFlow("")

    // Admin List of workers flow
    val workers: StateFlow<List<User>> = repository.allUsers
        .map { list -> list.filter { it.role == "worker" } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered workers based on search query
    val filteredWorkers: StateFlow<List<User>> = combine(workers, searchQuery) { list, query ->
        if (query.isBlank()) {
            list
        } else {
            list.filter { 
                it.name.contains(query, ignoreCase = true) || 
                it.workerId.contains(query, ignoreCase = true) ||
                it.phoneNumber.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active worker's state flows
    private val _attendanceList = MutableStateFlow<List<Attendance>>(emptyList())
    val attendanceList: StateFlow<List<Attendance>> = _attendanceList.asStateFlow()

    private val _advancesList = MutableStateFlow<List<Advance>>(emptyList())
    val advancesList: StateFlow<List<Advance>> = _advancesList.asStateFlow()

    private val _payrollHistoryList = MutableStateFlow<List<PayrollHistory>>(emptyList())
    val payrollHistoryList: StateFlow<List<PayrollHistory>> = _payrollHistoryList.asStateFlow()

    // Calculated Payroll summary for selected worker/month
    private val _calculatedPayroll = MutableStateFlow<PayrollSummary?>(null)
    val calculatedPayroll: StateFlow<PayrollSummary?> = _calculatedPayroll.asStateFlow()

    init {
        // Seed database if empty
        viewModelScope.launch {
            repository.allUsers.first().let {
                if (it.isEmpty()) {
                    seedDatabase()
                }
            }
        }

        // Live observation of selected worker & month to reload detailed lists
        viewModelScope.launch {
            combine(selectedWorker, selectedMonth) { worker, month ->
                Pair(worker, month)
            }.collect { (worker, month) ->
                if (worker != null) {
                    loadWorkerDetails(worker.workerId, month)
                }
            }
        }
    }

    private fun loadWorkerDetails(workerId: String, month: String) {
        viewModelScope.launch {
            // Get attendance for worker + month
            repository.getAttendanceForWorkerAndMonth(workerId, month).collect { atts ->
                _attendanceList.value = atts
                recalculateUiPayroll(workerId, month, atts)
            }
        }

        viewModelScope.launch {
            // Get advances for worker + month
            repository.getAdvancesForWorkerAndMonth(workerId, month).collect { advs ->
                _advancesList.value = advs
                // Re-trigger payroll calculation to incorporate advance changes
                recalculateUiPayroll(workerId, month, _attendanceList.value)
            }
        }

        viewModelScope.launch {
            // Get payroll history
            repository.getPayrollHistoryForWorker(workerId).collect { histories ->
                _payrollHistoryList.value = histories
            }
        }
    }

    private suspend fun recalculateUiPayroll(workerId: String, month: String, atts: List<Attendance>) {
        val worker = repository.getUserByWorkerId(workerId) ?: return
        val advances = repository.getAdvancesForWorkerAndMonth(workerId, month).first()
        val unpaidAdvanceSum = advances.filter { !it.isPaid }.sumOf { it.amount }

        val summary = PayrollEngine.calculateMonthlyPayroll(
            baseSalary = worker.baseSalary,
            monthStr = month,
            attendances = atts,
            unpaidAdvances = unpaidAdvanceSum
        )
        _calculatedPayroll.value = summary
    }

    // AUTH ACTIONS
    fun login(phoneNumber: String, pin: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val allUsers = repository.allUsers.first()
            val formattedPhone = if (phoneNumber.startsWith("+")) phoneNumber else "+91$phoneNumber"
            
            // Simulating authenticating PIN -> matches if we has standard or newly added user
            val matchedUser = allUsers.find { 
                it.phoneNumber == formattedPhone || it.phoneNumber.endsWith(phoneNumber)
            }

            if (matchedUser != null) {
                // Check if user is active
                if (!matchedUser.isActive) {
                    onError("This account is currently inactive")
                    return@launch
                }
                
                // Allow PIN "123456" as dummy OTP or any numeric OTP
                if (pin == "123456" || pin.length == 6) {
                    sessionManager.login(
                        uid = matchedUser.uid,
                        name = matchedUser.name,
                        role = matchedUser.role,
                        phoneNumber = matchedUser.phoneNumber,
                        workerId = matchedUser.workerId
                    )
                    // If worker logs in as themselves, auto select it
                    if (matchedUser.role == "worker") {
                        selectedWorker.value = matchedUser
                    }
                    onSuccess()
                } else {
                    onError("Incorrect OTP code entered. Try '123456'")
                }
            } else {
                onError("Phone number not registered in Chaudhary Agros system")
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        sessionManager.logout()
        selectedWorker.value = null
        _attendanceList.value = emptyList()
        _advancesList.value = emptyList()
        _payrollHistoryList.value = emptyList()
        _calculatedPayroll.value = null
        onSuccess()
    }

    // WORKER MANAGEMENT ACTIONS
    fun addWorker(name: String, phoneNumber: String, baseSalary: Double) {
        viewModelScope.launch {
            val all = workers.value
            val nextNumber = all.size + 1
            val workerId = String.format("CA-%03d", nextNumber)
            val uid = "worker_$workerId"
            
            val cleanPhone = if (phoneNumber.startsWith("+")) phoneNumber else "+91$phoneNumber"

            val user = User(
                uid = uid,
                name = name,
                phoneNumber = cleanPhone,
                workerId = workerId,
                photoUrl = null,
                baseSalary = baseSalary,
                role = "worker",
                isActive = true
            )
            repository.insertUser(user)
        }
    }

    fun updateWorker(user: User) {
        viewModelScope.launch {
            repository.updateUser(user)
            if (selectedWorker.value?.workerId == user.workerId) {
                selectedWorker.value = user
            }
        }
    }

    // ATTENDANCE ACTIONS
    fun markWorkerAttendance(workerId: String, date: String, status: String, otDepartureTime: String?) {
        viewModelScope.launch {
            val docId = "${workerId}_$date"
            val month = date.substring(0, 7) // YYYY-MM
            val isSunday = LocalDate.parse(date).dayOfWeek == java.time.DayOfWeek.SUNDAY
            
            val otHours = if (status == "present") {
                PayrollEngine.calculateOtHours(otDepartureTime)
            } else {
                0.0
            }

            val attendance = Attendance(
                docId = docId,
                workerId = workerId,
                date = date,
                month = month,
                status = status,
                isSunday = isSunday,
                otDepartureTime = if (status == "present") otDepartureTime else null,
                otHours = otHours,
                markedBy = currentUser.value?.uid ?: "admin_system"
            )
            repository.insertAttendance(attendance)
            
            // Reload details
            selectedWorker.value?.let {
                if (it.workerId == workerId) {
                    loadWorkerDetails(workerId, selectedMonth.value)
                }
            }
        }
    }

    // ADVANCE ACTIONS
    fun addAdvance(workerId: String, amount: Double, note: String, date: String = LocalDate.now().toString()) {
        viewModelScope.launch {
            val month = date.substring(0, 7)
            val advance = Advance(
                workerId = workerId,
                amount = amount,
                date = date,
                month = month,
                note = note,
                isPaid = false,
                createdBy = currentUser.value?.uid ?: "admin_system"
            )
            repository.insertAdvance(advance)
        }
    }

    fun toggleAdvancePaid(id: Int, isPaid: Boolean) {
        viewModelScope.launch {
            repository.updateAdvanceStatus(id, isPaid)
        }
    }

    fun deleteAdvance(id: Int) {
        viewModelScope.launch {
            repository.deleteAdvanceById(id)
        }
    }

    // PAYROLL HISTORY ACTIONS
    fun finalizeAndPayPayroll(workerId: String, workerName: String, month: String) {
        viewModelScope.launch {
            val summary = _calculatedPayroll.value ?: return@launch
            val docId = "${workerId}_$month"
            
            val payroll = PayrollHistory(
                docId = docId,
                workerId = workerId,
                workerName = workerName,
                month = month,
                baseSalary = summary.baseSalary,
                totalPresentDays = summary.totalPresentDays,
                totalHalfDays = summary.totalHalfDays,
                totalAbsentDays = summary.totalAbsentDays,
                paidSundays = summary.paidSundays,
                unpaidSundays = summary.unpaidSundays,
                totalOtHours = summary.totalOtHours,
                otAmount = summary.otAmount,
                totalAdvance = summary.totalAdvance,
                sundayDeductions = summary.sundayDeductions,
                earnedSalary = summary.earnedSalary,
                netSalary = summary.netSalary,
                paidBy = currentUser.value?.uid ?: "admin_system"
            )
            repository.insertPayroll(payroll)

            // Auto-mark advances as Paid because they were deducted from salary this month
            val advances = repository.getAdvancesForWorkerAndMonth(workerId, month).first()
            advances.forEach { adv ->
                if (!adv.isPaid) {
                    repository.updateAdvanceStatus(adv.id, true)
                }
            }

            // Reload details
            loadWorkerDetails(workerId, month)
        }
    }

    // SEED DATABASE CODE
    private suspend fun seedDatabase() {
        Log.d("MainViewModel", "Seeding initial Chaudhary Agros database...")
        
        // 1. Insert Owner Admin profile
        val admin = User(
            uid = "admin_owner",
            name = "Keshav Chaudhary",
            phoneNumber = "+919876543210",
            workerId = "CA-000",
            photoUrl = null,
            baseSalary = 0.0,
            role = "admin",
            isActive = true
        )
        repository.insertUser(admin)

        // 2. Insert standard Workers
        val worker1 = User(
            uid = "worker_CA001",
            name = "Ramesh Kumar",
            phoneNumber = "+919999999999",
            workerId = "CA-001",
            photoUrl = null,
            baseSalary = 12000.0,
            role = "worker",
            isActive = true
        )
        val worker2 = User(
            uid = "worker_CA002",
            name = "Suresh Lal",
            phoneNumber = "+918888888888",
            workerId = "CA-002",
            photoUrl = null,
            baseSalary = 15000.0,
            role = "worker",
            isActive = true
        )
        val worker3 = User(
            uid = "worker_CA003",
            name = "Vikas Yadav",
            phoneNumber = "+917777777777",
            workerId = "CA-003",
            photoUrl = null,
            baseSalary = 10000.0,
            role = "worker",
            isActive = true
        )
        
        repository.insertUser(worker1)
        repository.insertUser(worker2)
        repository.insertUser(worker3)

        // Seed some history for June 2026 (matching current date: 2026-06-06)
        val currentMonth = "2026-06"
        val juneDates = listOf(
            "2026-06-01", "2026-06-02", "2026-06-03", "2026-06-04", "2026-06-05", "2026-06-06"
        )
        
        // Ramesh logged work
        val atts = mutableListOf<Attendance>()
        for (d in juneDates) {
            atts.add(Attendance(
                docId = "CA-001_$d",
                workerId = "CA-001",
                date = d,
                month = currentMonth,
                status = if (d == "2026-06-03") "half_day" else "present",
                isSunday = false,
                otDepartureTime = if (d == "2026-06-05") "20:00" else null, // 2 hours OT
                otHours = if (d == "2026-06-05") 2.0 else 0.0,
                markedBy = "admin_owner"
            ))
        }
        
        // Suresh logged work
        for (d in juneDates) {
            atts.add(Attendance(
                docId = "CA-002_$d",
                workerId = "CA-002",
                date = d,
                month = currentMonth,
                status = if (d == "2026-06-04") "absent" else "present",
                isSunday = false,
                otDepartureTime = "19:00", // 1 hour OT on other days
                otHours = if (d != "2026-06-04") 1.0 else 0.0,
                markedBy = "admin_owner"
            ))
        }

        repository.insertAllAttendance(atts)

        // Seed advances
        repository.insertAdvance(Advance(
            workerId = "CA-001",
            amount = 1500.0,
            date = "2026-06-02",
            month = currentMonth,
            note = "Medical checkup",
            isPaid = false,
            createdBy = "admin_owner"
        ))

        repository.insertAdvance(Advance(
            workerId = "CA-002",
            amount = 3000.0,
            date = "2026-06-03",
            month = currentMonth,
            note = "Home repair advance",
            isPaid = false,
            createdBy = "admin_owner"
        ))

        // Create precalculated salaries for historic May 2026 (simulation)
        val mayMonth = "2026-05"
        repository.insertPayroll(PayrollHistory(
            docId = "CA-001_$mayMonth",
            workerId = "CA-001",
            workerName = "Ramesh Kumar",
            month = mayMonth,
            baseSalary = 12000.0,
            totalPresentDays = 24,
            totalHalfDays = 1,
            totalAbsentDays = 1,
            paidSundays = 4,
            unpaidSundays = 0,
            totalOtHours = 12.0,
            otAmount = 600.0,
            totalAdvance = 500.0,
            sundayDeductions = 0.0,
            earnedSalary = 11100.0,
            netSalary = 11200.0,
            paidBy = "admin_owner"
        ))

        repository.insertPayroll(PayrollHistory(
            docId = "CA-002_$mayMonth",
            workerId = "CA-002",
            workerName = "Suresh Lal",
            month = mayMonth,
            baseSalary = 15000.0,
            totalPresentDays = 25,
            totalHalfDays = 0,
            totalAbsentDays = 1,
            paidSundays = 4,
            unpaidSundays = 0,
            totalOtHours = 15.5,
            otAmount = 968.75,
            totalAdvance = 1000.0,
            sundayDeductions = 0.0,
            earnedSalary = 14500.0,
            netSalary = 14468.75,
            paidBy = "admin_owner"
        ))
    }
}
