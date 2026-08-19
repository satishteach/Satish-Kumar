package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Daily Mid-Day Meal Log Entity (Matching Official Jharkhand MDM Register)
 */
@Entity(tableName = "daily_mdm_logs")
data class MdmDailyLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // Format: YYYY-MM-DD
    val dayNumber: Int = 1, // 1 to 31
    val dayOfWeek: String = "Monday", // Monday, Tuesday, etc.
    // Attendance counts
    val balvatikaAttendance: Int = 0, // बाल वाटिका
    val primaryAttendance: Int = 0, // 1 to 5 (I to V)
    val upperPrimaryAttendance: Int = 0, // VI to VIII
    // Expenditure in Rupees
    val costBalvatika: Double = 0.0,
    val costPrimary: Double = 0.0,
    val costUpperPrimary: Double = 0.0,
    val totalCost: Double = 0.0,
    // Foodgrains in Kg
    val grainBalvatikaKg: Double = 0.0,
    val grainPrimaryKg: Double = 0.0,
    val grainUpperPrimaryKg: Double = 0.0,
    val totalGrainKg: Double = 0.0,
    // Specials & Menu
    val isHoliday: Boolean = false,
    val holidayReason: String = "", // "रविवार", "अन्य अवकाश"
    val menuServed: String = "दाल,भात,सब्जी", // "दाल,भात,सब्जी अंडा/फल", "हरी सब्जीयुक्त खिचड़ी,चोखा,पापड़"
    val eggsDistributed: Int = 0,
    val ragiDistributed: Int = 0,
    val cooksPresent: Int = 4,
    val remarks: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    // Backward compatibility helpers
    val ricePrimaryKg: Double get() = grainPrimaryKg
    val riceUpperPrimaryKg: Double get() = grainUpperPrimaryKg
    val totalRiceKg: Double get() = totalGrainKg
    val cookingCostPrimary: Double get() = costPrimary
    val cookingCostUpperPrimary: Double get() = costUpperPrimary
    val eggCost: Double get() = eggsDistributed * 6.00
    val totalCookingCost: Double get() = totalCost
}
