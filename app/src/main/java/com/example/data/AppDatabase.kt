package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY name ASC")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE role = :role ORDER BY name ASC")
    fun getUsersByRole(role: String): Flow<List<User>>

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserById(uid: String): User?

    @Query("SELECT * FROM users WHERE workerId = :workerId LIMIT 1")
    suspend fun getUserByWorkerId(workerId: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance WHERE workerId = :workerId ORDER BY date ASC")
    fun getAttendanceForWorker(workerId: String): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE workerId = :workerId AND month = :month ORDER BY date ASC")
    fun getAttendanceForWorkerAndMonth(workerId: String, month: String): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE month = :month ORDER BY date ASC")
    fun getAttendanceForMonth(month: String): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE docId = :docId LIMIT 1")
    suspend fun getAttendanceByDocId(docId: String): Attendance?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: Attendance)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAttendance(attendances: List<Attendance>)

    @Delete
    suspend fun deleteAttendance(attendance: Attendance)
}

@Dao
interface AdvanceDao {
    @Query("SELECT * FROM advances WHERE workerId = :workerId ORDER BY date DESC")
    fun getAdvancesForWorker(workerId: String): Flow<List<Advance>>

    @Query("SELECT * FROM advances WHERE workerId = :workerId AND month = :month ORDER BY date DESC")
    fun getAdvancesForWorkerAndMonth(workerId: String, month: String): Flow<List<Advance>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdvance(advance: Advance)

    @Query("UPDATE advances SET isPaid = :isPaid WHERE id = :id")
    suspend fun updateAdvanceStatus(id: Int, isPaid: Boolean)

    @Query("DELETE FROM advances WHERE id = :id")
    suspend fun deleteAdvanceById(id: Int)
}

@Dao
interface PayrollDao {
    @Query("SELECT * FROM payroll_history WHERE workerId = :workerId ORDER BY month DESC")
    fun getPayrollHistoryForWorker(workerId: String): Flow<List<PayrollHistory>>

    @Query("SELECT * FROM payroll_history WHERE workerId = :workerId AND month = :month LIMIT 1")
    suspend fun getPayrollForWorkerAndMonth(workerId: String, month: String): PayrollHistory?

    @Query("SELECT * FROM payroll_history WHERE month = :month ORDER BY workerName ASC")
    fun getAllPayrollForMonth(month: String): Flow<List<PayrollHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayroll(payroll: PayrollHistory)
}

@Database(
    entities = [User::class, Attendance::class, Advance::class, PayrollHistory::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun advanceDao(): AdvanceDao
    abstract fun payrollDao(): PayrollDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "chaudhary_agros_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
