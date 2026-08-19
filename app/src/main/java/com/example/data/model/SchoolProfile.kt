package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Cook / Helper details
 */
data class CookHelperInfo(
    val id: Int,
    val name: String,
    val daysWorked: Int = 25,
    val daysAbsent: Int = 0,
    val remarks: String = ""
)

/**
 * School Info & Government MDM Norms / Rates Profile (Jharkhand Panki / Palamu Format)
 */
@Entity(tableName = "school_profile")
data class SchoolProfile(
    @PrimaryKey
    val id: Int = 1,
    val schoolName: String = "GOVT UMS CHAUPHAL, PANKI (W)",
    val udiseCode: String = "20020302501",
    val district: String = "Palamu (पलामू)",
    val block: String = "PANKI (पांकी)",
    val cluster: String = "GOVT MS TAIYA",
    val sankulName: String = "GOVT MS TAIYA",
    val panchayat: String = "PAKARIYA",
    val village: String = "CHAUPHAL",
    val category: String = "COMPOSITE",
    val financialYear: String = "2026-2027",
    val headmasterName: String = "प्रधानाध्यापक (Headmaster)",
    val mobileNumber: String = "9876543210",
    // Enrolled students
    val enrolledBalvatika: Int = 0,
    val enrolledPrimary: Int = 121,
    val enrolledUpperPrimary: Int = 250,
    // Official Cooking Cost Rates per child
    val rateBalvatika: Double = 6.78,
    val ratePrimary: Double = 6.78, // ₹6.78
    val rateUpperPrimary: Double = 10.17, // ₹10.17
    val rateEggPerUnit: Double = 6.00, // ₹6.00
    val rateRagiPerUnit: Double = 4.15, // ₹4.15
    // Foodgrain Grams
    val rateRiceBalvatikaGrams: Double = 100.0,
    val rateRicePrimaryGrams: Double = 100.0, // 100g
    val rateRiceUpperPrimaryGrams: Double = 150.0, // 150g
    // Opening Balances & Receipts (राशि उपयोगिता पूर्व माह का शेष)
    val prevBalanceCostBalvatika: Double = 0.0,
    val prevBalanceCostPrimary: Double = -26489.92,
    val prevBalanceCostUpperPrimary: Double = -120097.46,
    val receivedCostBalvatika: Double = 0.0,
    val receivedCostPrimary: Double = 0.0,
    val receivedCostUpperPrimary: Double = 0.0,
    // Foodgrain Opening & Receipts (खाद्यान्न कि०ग्रा० में पूर्व माह का शेष)
    val prevBalanceGrainBalvatika: Double = 0.0,
    val prevBalanceGrainPrimary: Double = -574.900,
    val prevBalanceGrainUpperPrimary: Double = -2792.350,
    val receivedGrainBalvatika: Double = 0.0,
    val receivedGrainPrimary: Double = 400.000,
    val receivedGrainUpperPrimary: Double = 1400.000,
    // Egg/Fruit Opening & Receipts (अंडा फल उपयोगिता पूर्व माह का शेष)
    val prevBalanceEggBalvatika: Double = 0.0,
    val prevBalanceEggPrimary: Double = -18876.00,
    val prevBalanceEggUpperPrimary: Double = -86989.00,
    val receivedEggBalvatika: Double = 0.0,
    val receivedEggPrimary: Double = 20760.00,
    val receivedEggUpperPrimary: Double = 25817.00,
    // Ragi/Madua Opening & Receipts (रागी/मडुआ उपयोगिता पूर्व माह का शेष)
    val prevBalanceRagiBalvatika: Double = 0.0,
    val prevBalanceRagiPrimary: Double = -819.65,
    val prevBalanceRagiUpperPrimary: Double = 7526.60,
    val receivedRagiBalvatika: Double = 0.0,
    val receivedRagiPrimary: Double = 0.0,
    val receivedRagiUpperPrimary: Double = 0.0,
    // Cooks list (comma/semicolon-separated string for easy Room persistence)
    val cooksNames: String = "KANTI DEVI,SANTA DEVI,RANJU KUNWAR,SANJU DEVI",
    val initialOpeningStockKg: Double = 1800.0
) {
    val rateCookingPrimary: Double get() = ratePrimary
    val rateCookingUpperPrimary: Double get() = rateUpperPrimary
    val cookList: List<String> get() = cooksNames.split(",").map { it.trim() }.filter { it.isNotBlank() }
}
