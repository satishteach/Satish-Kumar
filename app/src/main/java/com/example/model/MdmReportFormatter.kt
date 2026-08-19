package com.example.model

import com.example.data.model.MdmDailyLog
import com.example.data.model.RiceStockEntry
import com.example.data.model.SchoolProfile
import java.util.Locale

data class MonthlyMdmSummary(
    val monthName: String,
    val year: String,
    val totalServingDays: Int,
    val totalHolidaysCount: Int = 0,
    val totalPrimaryMeals: Int,
    val totalUpperPrimaryMeals: Int,
    val totalMealsServed: Int,
    val totalRicePrimaryKg: Double,
    val totalRiceUpperPrimaryKg: Double,
    val totalRiceConsumedKg: Double,
    val totalCookingCostPrimary: Double,
    val totalCookingCostUpperPrimary: Double,
    val totalEggCost: Double,
    val totalCookingCostSpent: Double,
    val totalEggsDistributed: Int,
    // Stock reconciliation
    val openingRiceStockKg: Double,
    val receivedRiceStockKg: Double,
    val closingRiceStockKg: Double,
    val dailyLogs: List<MdmDailyLog>
)

object MdmReportFormatter {

    /**
     * Standard Jharkhand MDM Daily SMS Format
     * Example: MDM 20010100101 18-08-2026 P:105 UP:78 T:183 E:183
     */
    fun generateDailySmsText(
        log: MdmDailyLog,
        profile: SchoolProfile
    ): String {
        val dateFormatted = try {
            val parts = log.date.split("-")
            "${parts[2]}/${parts[1]}/${parts[0]}"
        } catch (e: Exception) {
            log.date
        }
        val total = log.primaryAttendance + log.upperPrimaryAttendance
        return "MDM ${profile.udiseCode} $dateFormatted P:${log.primaryAttendance} UP:${log.upperPrimaryAttendance} T:$total E:${log.eggsDistributed}"
    }

    /**
     * Rich WhatsApp message for Headmaster / CRCC / BEEO daily reporting
     */
    fun generateDailyWhatsAppMessage(
        log: MdmDailyLog,
        profile: SchoolProfile,
        menuItem: WeeklyMenuItem
    ): String {
        val totalAttendance = log.primaryAttendance + log.upperPrimaryAttendance
        return buildString {
            appendLine("🍛 *झारखंड मध्याह्न भोजन योजना (PM POSHAN)* 🍛")
            appendLine("🏫 *विद्यालय:* ${profile.schoolName}")
            appendLine("🔢 *U-DISE कोड:* ${profile.udiseCode}")
            appendLine("📍 *प्रखंड/जिला:* ${profile.block}, ${profile.district}")
            appendLine("📅 *दिनांक:* ${log.date} (${menuItem.dayHindi})")
            appendLine("━━━━━━━━━━━━━━━━━━━")
            appendLine("👥 *लाभान्वित छात्र उपस्थिति:*")
            appendLine("  • प्राथमिक (कक्षा 1-5): *${log.primaryAttendance}*")
            appendLine("  • उच्च प्राथमिक (कक्षा 6-8): *${log.upperPrimaryAttendance}*")
            appendLine("  • *कुल उपस्थिति:* *${totalAttendance}*")
            if (log.eggsDistributed > 0) {
                appendLine("  • अंडा/फल वितरित: *${log.eggsDistributed}*")
            }
            appendLine("━━━━━━━━━━━━━━━━━━━")
            appendLine("🍚 *चावल खपत:*")
            appendLine("  • प्राथमिक: ${String.format(Locale.US, "%.3f", log.ricePrimaryKg)} kg")
            appendLine("  • उच्च प्राथमिक: ${String.format(Locale.US, "%.3f", log.riceUpperPrimaryKg)} kg")
            appendLine("  • *कुल चावल:* *${String.format(Locale.US, "%.3f", log.totalRiceKg)} kg*")
            appendLine("━━━━━━━━━━━━━━━━━━━")
            appendLine("💰 *कुक-कम-कॉस्ट (परिवर्तन लागत):*")
            appendLine("  • प्राथमिक: ₹${String.format(Locale.US, "%.2f", log.cookingCostPrimary)}")
            appendLine("  • उच्च प्राथमिक: ₹${String.format(Locale.US, "%.2f", log.cookingCostUpperPrimary)}")
            if (log.eggCost > 0) {
                appendLine("  • अंडा/फल व्यय: ₹${String.format(Locale.US, "%.2f", log.eggCost)}")
            }
            appendLine("  • *कुल व्यय:* *₹${String.format(Locale.US, "%.2f", log.totalCookingCost)}*")
            appendLine("━━━━━━━━━━━━━━━━━━━")
            appendLine("🍲 *मेनू:* ${menuItem.menuTitleHindi}")
            if (log.remarks.isNotBlank()) {
                appendLine("📝 *टिप्पणी:* ${log.remarks}")
            }
            appendLine("━━━━━━━━━━━━━━━━━━━")
            appendLine("✍️ *प्रभारी/प्रधानाध्यापक:* ${profile.headmasterName}")
        }
    }

    /**
     * Computes the complete monthly aggregation from logs and stock inward entries
     */
    fun computeMonthlySummary(
        monthName: String,
        year: String,
        monthPrefix: String, // e.g. "2026-08"
        logs: List<MdmDailyLog>,
        stockReceipts: List<RiceStockEntry>,
        initialOpeningStock: Double,
        customWorkingDays: Int? = null
    ): MonthlyMdmSummary {
        // Only count days where MDM was actually served and not a holiday
        val actualServingDays = logs.count { !it.isHoliday && (it.primaryAttendance > 0 || it.upperPrimaryAttendance > 0 || it.balvatikaAttendance > 0) }
        val holidaysCount = logs.count { it.isHoliday }
        val totalServingDays = customWorkingDays ?: actualServingDays

        var totalPrimaryMeals = 0
        var totalUpperPrimaryMeals = 0
        var totalRicePrimaryKg = 0.0
        var totalRiceUpperPrimaryKg = 0.0
        var totalRiceConsumedKg = 0.0
        var totalCookingCostPrimary = 0.0
        var totalCookingCostUpperPrimary = 0.0
        var totalEggCost = 0.0
        var totalCookingCostSpent = 0.0
        var totalEggsDistributed = 0

        for (log in logs) {
            totalPrimaryMeals += log.primaryAttendance
            totalUpperPrimaryMeals += log.upperPrimaryAttendance
            totalRicePrimaryKg += log.ricePrimaryKg
            totalRiceUpperPrimaryKg += log.riceUpperPrimaryKg
            totalRiceConsumedKg += log.totalRiceKg
            totalCookingCostPrimary += log.cookingCostPrimary
            totalCookingCostUpperPrimary += log.cookingCostUpperPrimary
            totalEggCost += log.eggCost
            totalCookingCostSpent += log.totalCookingCost
            totalEggsDistributed += log.eggsDistributed
        }

        val totalMealsServed = totalPrimaryMeals + totalUpperPrimaryMeals
        val receivedRiceStockKg = stockReceipts.filter { it.date.startsWith(monthPrefix) }.sumOf { it.quantityKg }
        val closingRiceStockKg = initialOpeningStock + receivedRiceStockKg - totalRiceConsumedKg

        return MonthlyMdmSummary(
            monthName = monthName,
            year = year,
            totalServingDays = totalServingDays,
            totalHolidaysCount = holidaysCount,
            totalPrimaryMeals = totalPrimaryMeals,
            totalUpperPrimaryMeals = totalUpperPrimaryMeals,
            totalMealsServed = totalMealsServed,
            totalRicePrimaryKg = totalRicePrimaryKg,
            totalRiceUpperPrimaryKg = totalRiceUpperPrimaryKg,
            totalRiceConsumedKg = totalRiceConsumedKg,
            totalCookingCostPrimary = totalCookingCostPrimary,
            totalCookingCostUpperPrimary = totalCookingCostUpperPrimary,
            totalEggCost = totalEggCost,
            totalCookingCostSpent = totalCookingCostSpent,
            totalEggsDistributed = totalEggsDistributed,
            openingRiceStockKg = initialOpeningStock,
            receivedRiceStockKg = receivedRiceStockKg,
            closingRiceStockKg = closingRiceStockKg,
            dailyLogs = logs
        )
    }

    /**
     * Generates Official MCR (Monthly Consumption Report) text format
     */
    fun generateOfficialMcrReportText(
        summary: MonthlyMdmSummary,
        profile: SchoolProfile
    ): String {
        return generateMcrTextReport(summary, profile)
    }

    fun generateMcrTextReport(
        summary: MonthlyMdmSummary,
        profile: SchoolProfile
    ): String {
        return buildString {
            appendLine("================================================================")
            appendLine("   झारखंड मध्याह्न भोजन प्राधिकरण (PM POSHAN SCHEME - JHARKHAND)")
            appendLine("          मासिक उपभोग प्रतिवेदन (MONTHLY CONSUMPTION REPORT - MCR)")
            appendLine("================================================================")
            appendLine("विद्यालय का नाम : ${profile.schoolName}")
            appendLine("U-DISE कोड     : ${profile.udiseCode} | श्रेणी: ${profile.category}")
            appendLine("प्रखंड (Block)  : ${profile.block} | जिला: ${profile.district}")
            appendLine("संकुल: ${profile.sankulName} | पंचायत: ${profile.panchayat} | गाँव: ${profile.village}")
            appendLine("माह एवं वर्ष    : ${summary.monthName} ${summary.year}")
            appendLine("----------------------------------------------------------------")
            appendLine("1. भौतिक प्रगति (PHYSICAL PROGRESS):")
            appendLine("   - कुल कार्य दिवस (Days Served)     : ${summary.totalServingDays} दिन")
            appendLine("   - प्राथमिक कुल उपस्थिति (P 1-5)      : ${summary.totalPrimaryMeals} छात्र")
            appendLine("   - उच्च प्राथमिक कुल उपस्थिति (UP 6-8): ${summary.totalUpperPrimaryMeals} छात्र")
            appendLine("   - कुल लाभान्वित छात्र (Total Meals)  : ${summary.totalMealsServed}")
            appendLine("   - कुल अंडा/फल वितरित                : ${summary.totalEggsDistributed} नग")
            appendLine("----------------------------------------------------------------")
            appendLine("2. खाद्यान्न (चावल) विवरणी (RICE STOCK STATEMENT in KG):")
            appendLine("   - प्रारंभिक शेष (Opening Stock)     : ${String.format(Locale.US, "%.3f", summary.openingRiceStockKg)} kg")
            appendLine("   - माह में प्राप्त चावल (Received)      : ${String.format(Locale.US, "%.3f", summary.receivedRiceStockKg)} kg")
            appendLine("   - कुल उपलब्ध चावल (Total Available)  : ${String.format(Locale.US, "%.3f", summary.openingRiceStockKg + summary.receivedRiceStockKg)} kg")
            appendLine("   - प्राथमिक चावल खपत (Primary Rice)   : ${String.format(Locale.US, "%.3f", summary.totalRicePrimaryKg)} kg")
            appendLine("   - उच्च प्राथ. चावल खपत (Upper Rice)  : ${String.format(Locale.US, "%.3f", summary.totalRiceUpperPrimaryKg)} kg")
            appendLine("   - कुल चावल खपत (Total Consumed)     : ${String.format(Locale.US, "%.3f", summary.totalRiceConsumedKg)} kg")
            appendLine("   - अंतिम शेष चावल (Closing Balance)   : ${String.format(Locale.US, "%.3f", summary.closingRiceStockKg)} kg")
            appendLine("----------------------------------------------------------------")
            appendLine("3. वित्तीय प्रगति - कुकिंग कॉस्ट (FINANCIAL PROGRESS in ₹):")
            appendLine("   - प्राथमिक कुकिंग कॉस्ट (₹${profile.ratePrimary}/छात्र)  : ₹${String.format(Locale.US, "%.2f", summary.totalCookingCostPrimary)}")
            appendLine("   - उच्च प्राथमिक लागत (₹${profile.rateUpperPrimary}/छात्र)    : ₹${String.format(Locale.US, "%.2f", summary.totalCookingCostUpperPrimary)}")
            appendLine("   - अंडा/फल व्यय (₹${profile.rateEggPerUnit}/नग)         : ₹${String.format(Locale.US, "%.2f", summary.totalEggCost)}")
            appendLine("   - कुल व्यय राशि (Total Expenditure)  : ₹${String.format(Locale.US, "%.2f", summary.totalCookingCostSpent)}")
            appendLine("================================================================")
            appendLine("प्रमाणित किया जाता है कि उपर्युक्त विवरण विद्यालय के MDM पंजिका के")
            appendLine("अनुसार सत्य एवं सही है।")
            appendLine("")
            appendLine("हस्ताक्षर प्रभारी/प्रधानाध्यापक: ${profile.headmasterName}")
            appendLine("मोबा. नंबर: ${profile.mobileNumber}")
            appendLine("================================================================")
        }
    }
}
