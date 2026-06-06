package com.example.services

import com.example.data.Attendance
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.DayOfWeek

data class PayrollSummary(
    val baseSalary: Double,
    val dailyRate: Double,
    val hourlyRate: Double,
    val totalWorkingDays: Int,
    val totalPresentDays: Int,
    val totalHalfDays: Int,
    val totalAbsentDays: Int,
    val totalSundays: Int,
    val paidSundays: Int,
    val unpaidSundays: Int,
    val totalOtHours: Double,
    val otAmount: Double,
    val totalAdvance: Double,
    val sundayDeductions: Double,
    val earnedSalary: Double,
    val netSalary: Double
)

object PayrollEngine {

    // Shift: 09:00 -> 18:00 (8 paid hours).
    // Calculates OT Hours based on departure time string.
    fun calculateOtHours(departureTime: String?): Double {
        if (departureTime.isNullOrBlank()) return 0.0
        try {
            val parts = departureTime.split(":")
            if (parts.size != 2) return 0.0
            val hour = parts[0].toIntOrNull() ?: return 0.0
            val minute = parts[1].toIntOrNull() ?: return 0.0
            
            val departureMinutes = hour * 60 + minute
            val shiftEndMinutes = 18 * 60 // 18:00
            
            if (departureMinutes <= shiftEndMinutes) return 0.0
            val diffMinutes = departureMinutes - shiftEndMinutes
            return diffMinutes / 60.0
        } catch (e: Exception) {
            return 0.0
        }
    }

    // Main engine to calculate month summary based on workers' attendance and active advances
    fun calculateMonthlyPayroll(
        baseSalary: Double,
        monthStr: String, // format YYYY-MM (e.g. 2025-06)
        attendances: List<Attendance>,
        unpaidAdvances: Double
    ): PayrollSummary {
        val dailyRate = baseSalary / 30.0
        val hourlyRate = dailyRate / 8.0

        // Parse list of days in month
        val parts = monthStr.split("-")
        val year = parts[0].toInt()
        val monthVal = parts[1].toInt()
        val localDate = LocalDate.of(year, monthVal, 1)
        val lengthOfMonth = localDate.lengthOfMonth()

        // Index attendances by date for fast lookup (YYYY-MM-DD)
        val attMap = attendances.associateBy { it.date }

        var presentDays = 0
        var halfDays = 0
        var absentDays = 0
        var otHoursSum = 0.0

        // Generate all dates for of this month and inspect non-Sundays
        var totalSundays = 0
        val sundayLocalDates = mutableListOf<LocalDate>()

        for (day in 1..lengthOfMonth) {
            val date = LocalDate.of(year, monthVal, day)
            val dateStr = String.format("%04d-%02d-%02d", year, monthVal, day)
            val att = attMap[dateStr]

            if (date.dayOfWeek == DayOfWeek.SUNDAY) {
                totalSundays++
                sundayLocalDates.add(date)
            } else {
                // Non-Sunday analysis
                if (att != null) {
                    when (att.status) {
                        "present" -> presentDays++
                        "half_day" -> halfDays++
                        "absent" -> absentDays++
                    }
                    otHoursSum += att.otHours
                } else {
                    // Default to absent if not logged yet (or not marked)
                    absentDays++
                }
            }
        }

        // Sunday Rule logic
        var unpaidSundays = 0
        var paidSundays = 0

        if (absentDays >= 5) {
            // Rule B (5+ Absents Forfeit all Sundays)
            unpaidSundays = totalSundays
            paidSundays = 0
        } else {
            // Rule A (Sandwich Rule)
            for (sunDate in sundayLocalDates) {
                val nextMondayDate = sunDate.plusDays(1)
                val nextMondayStr = nextMondayDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                
                // Check if subsequent Monday is absent
                // Submited Monday condition: either absent in logged map, or not logged (which defaults to absent or not present? Let's check if logged in the db and status is "absent")
                val mondayAtt = attMap[nextMondayStr]
                val isMondayAbsent = mondayAtt?.status == "absent"

                if (isMondayAbsent) {
                    unpaidSundays++
                } else {
                    paidSundays++
                }
            }
        }

        // Ensure unpaid + paid sundays equals totalSundays
        val diff = totalSundays - (paidSundays + unpaidSundays)
        if (diff > 0) {
            paidSundays += diff
        }

        // Calculations
        // Earned Salary = (present_days * daily_rate) + (half_days * daily_rate * 0.5) + (paid_sundays * daily_rate)
        val earnedSalary = (presentDays * dailyRate) + (halfDays * dailyRate * 0.5) + (paidSundays * dailyRate)
        val otAmount = otHoursSum * hourlyRate
        val sundayDeductions = unpaidSundays * dailyRate
        
        // Net Salary = Earned Salary + OT Amount - Total Active Advance
        val netSalary = earnedSalary + otAmount - unpaidAdvances

        return PayrollSummary(
            baseSalary = baseSalary,
            dailyRate = dailyRate,
            hourlyRate = hourlyRate,
            totalWorkingDays = lengthOfMonth - totalSundays,
            totalPresentDays = presentDays,
            totalHalfDays = halfDays,
            totalAbsentDays = absentDays,
            totalSundays = totalSundays,
            paidSundays = paidSundays,
            unpaidSundays = unpaidSundays,
            totalOtHours = otHoursSum,
            otAmount = otAmount,
            totalAdvance = unpaidAdvances,
            sundayDeductions = sundayDeductions,
            earnedSalary = earnedSalary,
            netSalary = if (netSalary < 0) 0.0 else netSalary
        )
    }
}
