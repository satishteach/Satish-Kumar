package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * User Account for Login & Signup
 */
@Entity(tableName = "user_accounts")
data class UserAccount(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val udiseCode: String,
    val schoolName: String,
    val teacherName: String,
    val mobileNumber: String,
    val passwordHash: String,
    val district: String = "Palamu (पलामू)",
    val block: String = "PANKI (पांकी)",
    val panchayat: String = "PAKARIYA",
    val village: String = "CHAUPHAL",
    val sankul: String = "GOVT MS TAIYA",
    val createdAt: Long = System.currentTimeMillis()
)
