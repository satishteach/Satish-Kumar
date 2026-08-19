package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Daily Mid-Day Meal Log Entity
 */
@Entity(tableName = "daily_mdm_logs")
data class MdmDailyLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // Format: YYYY-MM-DD
    val dayOfWeek: String, // Monday, Tuesday, etc.
    val primaryAttendance: Int, // Class 1-5
    val upperPrimaryAttendance: Int, // Class 6-8
    val eggsDistributed: Int, // Egg/Fruit count
    val menuServed: String, // E.g. "चावल, दाल, हरी सब्जी"
    val ricePrimaryKg: Double,
    val riceUpperPrimaryKg: Double,
    val totalRiceKg: Double,
    val cookingCostPrimary: Double,
    val cookingCostUpperPrimary: Double,
    val eggCost: Double,
    val totalCookingCost: Double,
    val cooksPresent: Int = 1,
    val remarks: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
