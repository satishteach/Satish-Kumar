package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * School Info & Government MDM Norms / Rates Profile
 */
@Entity(tableName = "school_profile")
data class SchoolProfile(
    @PrimaryKey
    val id: Int = 1, // Single active school profile row
    val schoolName: String = "राजकीय उत्क्रमित मध्य विद्यालय (Govt. Upgraded Middle School)",
    val udiseCode: String = "20010100101",
    val district: String = "Ranchi (राँची)",
    val block: String = "Namkum (नामकुम)",
    val cluster: String = "Sankul-1",
    val category: String = "COMPOSITE", // "PRIMARY" (1-5), "UPPER_PRIMARY" (6-8), "COMPOSITE" (1-8)
    val headmasterName: String = "प्रधानाध्यापक (Headmaster)",
    val mobileNumber: String = "",
    val enrolledPrimary: Int = 120,
    val enrolledUpperPrimary: Int = 85,
    // Jharkhand PM POSHAN Rates per child
    val rateCookingPrimary: Double = 5.45, // ₹5.45 per student
    val rateCookingUpperPrimary: Double = 8.17, // ₹8.17 per student
    val rateRicePrimaryGrams: Double = 100.0, // 100g per student
    val rateRiceUpperPrimaryGrams: Double = 150.0, // 150g per student
    val rateEggPerUnit: Double = 6.00, // ₹6.00 per egg/fruit
    val initialOpeningStockKg: Double = 150.0 // Initial Rice stock in kg
)
