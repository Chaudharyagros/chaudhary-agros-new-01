package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val uid: String,
    val name: String,
    val phoneNumber: String,
    val workerId: String,
    val photoUrl: String?,
    val baseSalary: Double,
    val role: String, // "admin" | "worker"
    val isActive: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "attendance")
data class Attendance(
    @PrimaryKey val docId: String, // format: {workerId}_{YYYY-MM-DD}
    val workerId: String,
    val date: String, // YYYY-MM-DD
    val month: String, // YYYY-MM
    val status: String, // "present" | "absent" | "half_day" | "sunday" | "sunday_unpaid"
    val isSunday: Boolean,
    val otDepartureTime: String?, // format: HH:mm (e.g. 20:30) or null
    val otHours: Double,
    val markedBy: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "advances")
data class Advance(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workerId: String,
    val amount: Double,
    val date: String, // YYYY-MM-DD
    val month: String, // YYYY-MM
    val note: String,
    val isPaid: Boolean,
    val createdAt: Long = System.currentTimeMillis(),
    val createdBy: String
)

@Entity(tableName = "payroll_history")
data class PayrollHistory(
    @PrimaryKey val docId: String, // format: {workerId}_{YYYY-MM}
    val workerId: String,
    val workerName: String,
    val month: String, // YYYY-MM
    val baseSalary: Double,
    val totalPresentDays: Int,
    val totalHalfDays: Int,
    val totalAbsentDays: Int,
    val paidSundays: Int,
    val unpaidSundays: Int,
    val totalOtHours: Double,
    val otAmount: Double,
    val totalAdvance: Double,
    val sundayDeductions: Double,
    val earnedSalary: Double,
    val netSalary: Double,
    val paidAt: Long = System.currentTimeMillis(),
    val paidBy: String
)
