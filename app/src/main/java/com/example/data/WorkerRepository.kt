package com.example.data

import kotlinx.coroutines.flow.Flow

class WorkerRepository(
    private val userDao: UserDao,
    private val attendanceDao: AttendanceDao,
    private val advanceDao: AdvanceDao,
    private val payrollDao: PayrollDao
) {
    // User Operations
    val allUsers: Flow<List<User>> = userDao.getAllUsers()
    
    fun getUsersByRole(role: String): Flow<List<User>> = userDao.getUsersByRole(role)
    
    suspend fun getUserById(uid: String): User? = userDao.getUserById(uid)
    
    suspend fun getUserByWorkerId(workerId: String): User? = userDao.getUserByWorkerId(workerId)
    
    suspend fun insertUser(user: User) = userDao.insertUser(user)
    
    suspend fun updateUser(user: User) = userDao.updateUser(user)
    
    suspend fun deleteUser(user: User) = userDao.deleteUser(user)

    // Attendance Operations
    fun getAttendanceForWorker(workerId: String): Flow<List<Attendance>> = 
        attendanceDao.getAttendanceForWorker(workerId)

    fun getAttendanceForWorkerAndMonth(workerId: String, month: String): Flow<List<Attendance>> =
        attendanceDao.getAttendanceForWorkerAndMonth(workerId, month)

    fun getAttendanceForMonth(month: String): Flow<List<Attendance>> =
        attendanceDao.getAttendanceForMonth(month)

    suspend fun insertAttendance(attendance: Attendance) =
        attendanceDao.insertAttendance(attendance)

    suspend fun insertAllAttendance(attendances: List<Attendance>) =
        attendanceDao.insertAllAttendance(attendances)

    // Advance Operations
    fun getAdvancesForWorker(workerId: String): Flow<List<Advance>> =
        advanceDao.getAdvancesForWorker(workerId)

    fun getAdvancesForWorkerAndMonth(workerId: String, month: String): Flow<List<Advance>> =
        advanceDao.getAdvancesForWorkerAndMonth(workerId, month)

    suspend fun insertAdvance(advance: Advance) =
        advanceDao.insertAdvance(advance)

    suspend fun updateAdvanceStatus(id: Int, isPaid: Boolean) =
        advanceDao.updateAdvanceStatus(id, isPaid)

    suspend fun deleteAdvanceById(id: Int) =
        advanceDao.deleteAdvanceById(id)

    // Payroll Operations
    fun getPayrollHistoryForWorker(workerId: String): Flow<List<PayrollHistory>> =
        payrollDao.getPayrollHistoryForWorker(workerId)

    suspend fun getPayrollForWorkerAndMonth(workerId: String, month: String): PayrollHistory? =
        payrollDao.getPayrollForWorkerAndMonth(workerId, month)

    fun getAllPayrollForMonth(month: String): Flow<List<PayrollHistory>> =
        payrollDao.getAllPayrollForMonth(month)

    suspend fun insertPayroll(payroll: PayrollHistory) =
        payrollDao.insertPayroll(payroll)
}
