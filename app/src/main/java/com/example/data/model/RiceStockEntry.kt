package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Rice Stock Inward / Adjustment Entry
 */
@Entity(tableName = "rice_stock_entries")
data class RiceStockEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // Format: YYYY-MM-DD
    val type: String, // "RECEIVED" (from FCI/Godown), "ADJUSTMENT"
    val quantityKg: Double,
    val challanNo: String = "",
    val supplier: String = "FCI / Block Godown (प्रखंड खाद्यान्न)",
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
