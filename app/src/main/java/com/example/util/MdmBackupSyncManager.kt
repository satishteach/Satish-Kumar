package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.MdmDailyLog
import com.example.data.model.RiceStockEntry
import com.example.data.model.SchoolProfile
import com.example.model.WeeklyMenuItem
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BackupBundle(
    val version: Int = 1,
    val exportDate: String,
    val udiseCode: String,
    val schoolName: String,
    val profile: SchoolProfile?,
    val logs: List<MdmDailyLog>,
    val riceStockEntries: List<RiceStockEntry>,
    val weeklyMenu: Map<String, WeeklyMenuItem>
)

object MdmBackupSyncManager {

    /**
     * Serializes complete application state to a structured JSON string
     */
    fun createBackupJson(
        profile: SchoolProfile,
        logs: List<MdmDailyLog>,
        stocks: List<RiceStockEntry>,
        weeklyMenu: Map<String, WeeklyMenuItem>
    ): String {
        val root = JSONObject()
        root.put("app", "Jharkhand MDM Calculator & Register")
        root.put("version", 1)
        root.put("timestamp", System.currentTimeMillis())
        root.put("exportDate", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()))
        root.put("udiseCode", profile.udiseCode)
        root.put("schoolName", profile.schoolName)

        // 1. Profile
        val profObj = JSONObject().apply {
            put("schoolName", profile.schoolName)
            put("udiseCode", profile.udiseCode)
            put("district", profile.district)
            put("block", profile.block)
            put("cluster", profile.cluster)
            put("sankulName", profile.sankulName)
            put("panchayat", profile.panchayat)
            put("village", profile.village)
            put("financialYear", profile.financialYear)
            put("headmasterName", profile.headmasterName)
            put("mobileNumber", profile.mobileNumber)
            put("enrolledBalvatika", profile.enrolledBalvatika)
            put("enrolledPrimary", profile.enrolledPrimary)
            put("enrolledUpperPrimary", profile.enrolledUpperPrimary)
            put("rateBalvatika", profile.rateBalvatika)
            put("ratePrimary", profile.ratePrimary)
            put("rateUpperPrimary", profile.rateUpperPrimary)
            put("rateEggPerUnit", profile.rateEggPerUnit)
            put("rateRagiPerUnit", profile.rateRagiPerUnit)
            put("rateRiceBalvatikaGrams", profile.rateRiceBalvatikaGrams)
            put("rateRicePrimaryGrams", profile.rateRicePrimaryGrams)
            put("rateRiceUpperPrimaryGrams", profile.rateRiceUpperPrimaryGrams)
            put("cooksNames", profile.cooksNames)
            put("initialOpeningStockKg", profile.initialOpeningStockKg)
        }
        root.put("profile", profObj)

        // 2. Logs
        val logsArray = JSONArray()
        logs.forEach { log ->
            val obj = JSONObject().apply {
                put("date", log.date)
                put("dayOfWeek", log.dayOfWeek)
                put("isHoliday", log.isHoliday)
                put("holidayReason", log.holidayReason)
                put("balvatikaAttendance", log.balvatikaAttendance)
                put("primaryAttendance", log.primaryAttendance)
                put("upperPrimaryAttendance", log.upperPrimaryAttendance)
                put("costBalvatika", log.costBalvatika)
                put("costPrimary", log.costPrimary)
                put("costUpperPrimary", log.costUpperPrimary)
                put("totalCost", log.totalCost)
                put("grainBalvatikaKg", log.grainBalvatikaKg)
                put("grainPrimaryKg", log.grainPrimaryKg)
                put("grainUpperPrimaryKg", log.grainUpperPrimaryKg)
                put("totalGrainKg", log.totalGrainKg)
                put("eggsDistributed", log.eggsDistributed)
                put("ragiDistributed", log.ragiDistributed)
                put("menuServed", log.menuServed)
                put("cooksPresent", log.cooksPresent)
                put("remarks", log.remarks)
                put("timestamp", log.timestamp)
            }
            logsArray.put(obj)
        }
        root.put("logs", logsArray)

        // 3. Rice Stocks
        val stocksArray = JSONArray()
        stocks.forEach { st ->
            val obj = JSONObject().apply {
                put("date", st.date)
                put("type", st.type)
                put("quantityKg", st.quantityKg)
                put("challanNo", st.challanNo)
                put("supplier", st.supplier)
                put("notes", st.notes)
                put("timestamp", st.timestamp)
            }
            stocksArray.put(obj)
        }
        root.put("riceStockEntries", stocksArray)

        // 4. Weekly Menu
        val menuObj = JSONObject()
        weeklyMenu.forEach { (day, item) ->
            val itemObj = JSONObject().apply {
                put("dayOfWeek", item.dayOfWeek)
                put("dayHindi", item.dayHindi)
                put("menuTitleHindi", item.menuTitleHindi)
                put("menuTitleEnglish", item.menuTitleEnglish)
                put("hasEggOrFruit", item.hasEggOrFruit)
                put("ingredients", item.ingredients)
                put("specialNote", item.specialNote)
            }
            menuObj.put(day, itemObj)
        }
        root.put("weeklyMenu", menuObj)

        return root.toString(2)
    }

    /**
     * Parses a backup JSON string into a structured BackupBundle
     */
    fun parseBackupJson(jsonStr: String): BackupBundle {
        val root = JSONObject(jsonStr)
        val exportDate = root.optString("exportDate", "Unknown")
        val udise = root.optString("udiseCode", "")
        val schoolName = root.optString("schoolName", "")

        // Profile
        var profile: SchoolProfile? = null
        if (root.has("profile")) {
            val pObj = root.getJSONObject("profile")
            profile = SchoolProfile(
                schoolName = pObj.optString("schoolName", schoolName),
                udiseCode = pObj.optString("udiseCode", udise),
                district = pObj.optString("district", "Palamu (पलामू)"),
                block = pObj.optString("block", "PANKI (पांकी)"),
                cluster = pObj.optString("cluster", ""),
                sankulName = pObj.optString("sankulName", ""),
                panchayat = pObj.optString("panchayat", ""),
                village = pObj.optString("village", ""),
                financialYear = pObj.optString("financialYear", "2026-2027"),
                headmasterName = pObj.optString("headmasterName", ""),
                mobileNumber = pObj.optString("mobileNumber", ""),
                enrolledBalvatika = pObj.optInt("enrolledBalvatika", 0),
                enrolledPrimary = pObj.optInt("enrolledPrimary", 121),
                enrolledUpperPrimary = pObj.optInt("enrolledUpperPrimary", 250),
                rateBalvatika = pObj.optDouble("rateBalvatika", 6.78),
                ratePrimary = pObj.optDouble("ratePrimary", 6.78),
                rateUpperPrimary = pObj.optDouble("rateUpperPrimary", 10.17),
                rateEggPerUnit = pObj.optDouble("rateEggPerUnit", 6.00),
                rateRagiPerUnit = pObj.optDouble("rateRagiPerUnit", 4.15),
                cooksNames = pObj.optString("cooksNames", "KANTI DEVI,SANTA DEVI,RANJU KUNWAR,SANJU DEVI"),
                initialOpeningStockKg = pObj.optDouble("initialOpeningStockKg", 1800.0)
            )
        }

        // Logs
        val logsList = mutableListOf<MdmDailyLog>()
        if (root.has("logs")) {
            val logsArr = root.getJSONArray("logs")
            for (i in 0 until logsArr.length()) {
                val l = logsArr.getJSONObject(i)
                logsList.add(
                    MdmDailyLog(
                        date = l.getString("date"),
                        dayOfWeek = l.optString("dayOfWeek", ""),
                        isHoliday = l.optBoolean("isHoliday", false),
                        holidayReason = l.optString("holidayReason", ""),
                        balvatikaAttendance = l.optInt("balvatikaAttendance", 0),
                        primaryAttendance = l.optInt("primaryAttendance", 0),
                        upperPrimaryAttendance = l.optInt("upperPrimaryAttendance", 0),
                        costBalvatika = l.optDouble("costBalvatika", 0.0),
                        costPrimary = l.optDouble("costPrimary", 0.0),
                        costUpperPrimary = l.optDouble("costUpperPrimary", 0.0),
                        totalCost = l.optDouble("totalCost", 0.0),
                        grainBalvatikaKg = l.optDouble("grainBalvatikaKg", 0.0),
                        grainPrimaryKg = l.optDouble("grainPrimaryKg", 0.0),
                        grainUpperPrimaryKg = l.optDouble("grainUpperPrimaryKg", 0.0),
                        totalGrainKg = l.optDouble("totalGrainKg", 0.0),
                        eggsDistributed = l.optInt("eggsDistributed", 0),
                        ragiDistributed = l.optInt("ragiDistributed", 0),
                        menuServed = l.optString("menuServed", ""),
                        cooksPresent = l.optInt("cooksPresent", 4),
                        remarks = l.optString("remarks", ""),
                        timestamp = l.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        }

        // Stock Entries
        val stocksList = mutableListOf<RiceStockEntry>()
        if (root.has("riceStockEntries")) {
            val stocksArr = root.getJSONArray("riceStockEntries")
            for (i in 0 until stocksArr.length()) {
                val s = stocksArr.getJSONObject(i)
                stocksList.add(
                    RiceStockEntry(
                        date = s.getString("date"),
                        type = s.optString("type", "RECEIVED"),
                        quantityKg = s.optDouble("quantityKg", 0.0),
                        challanNo = s.optString("challanNo", ""),
                        supplier = s.optString("supplier", ""),
                        notes = s.optString("notes", ""),
                        timestamp = s.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        }

        // Weekly Menu
        val menuMap = mutableMapOf<String, WeeklyMenuItem>()
        if (root.has("weeklyMenu")) {
            val mObj = root.getJSONObject("weeklyMenu")
            val keys = mObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val itemObj = mObj.getJSONObject(k)
                menuMap[k] = WeeklyMenuItem(
                    dayOfWeek = itemObj.optString("dayOfWeek", k),
                    dayHindi = itemObj.optString("dayHindi", k),
                    menuTitleHindi = itemObj.optString("menuTitleHindi", ""),
                    menuTitleEnglish = itemObj.optString("menuTitleEnglish", ""),
                    hasEggOrFruit = itemObj.optBoolean("hasEggOrFruit", false),
                    ingredients = itemObj.optString("ingredients", ""),
                    specialNote = itemObj.optString("specialNote", "")
                )
            }
        }

        return BackupBundle(
            exportDate = exportDate,
            udiseCode = udise,
            schoolName = schoolName,
            profile = profile,
            logs = logsList,
            riceStockEntries = stocksList,
            weeklyMenu = menuMap
        )
    }

    /**
     * Saves backup JSON to a file and initiates Android Share Sheet
     */
    fun exportAndShareBackupFile(
        context: Context,
        profile: SchoolProfile,
        logs: List<MdmDailyLog>,
        stocks: List<RiceStockEntry>,
        weeklyMenu: Map<String, WeeklyMenuItem>
    ): File? {
        return try {
            val json = createBackupJson(profile, logs, stocks, weeklyMenu)
            val dateTag = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
            val safeSchool = profile.schoolName.replace("[^a-zA-Z0-9]".toRegex(), "_").take(15)
            val fileName = "MDM_BACKUP_${profile.udiseCode}_${safeSchool}_$dateTag.json"

            val backupDir = File(context.cacheDir, "backups")
            if (!backupDir.exists()) backupDir.mkdirs()

            val file = File(backupDir, fileName)
            FileOutputStream(file).use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            }

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "झारखंड MDM डेटा बैकअप: ${profile.schoolName}")
                putExtra(Intent.EXTRA_TEXT, "झारखंड मध्याह्न भोजन (MDM) ऐप डेटा बैकअप फाइल। U-DISE: ${profile.udiseCode} | रिकॉर्ड संख्या: ${logs.size}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "MDM बैकअप फाइल शेयर / सुरक्षित करें"))
            file
        } catch (e: Exception) {
            Toast.makeText(context, "बैकअप बनाने में त्रुटि: ${e.message}", Toast.LENGTH_LONG).show()
            null
        }
    }

    /**
     * Exports full monthly logs as a CSV file (Excel compatible)
     */
    fun exportAndShareCsv(
        context: Context,
        profile: SchoolProfile,
        logs: List<MdmDailyLog>,
        monthName: String
    ): File? {
        return try {
            val sb = StringBuilder()
            // CSV Header
            sb.append("दिनांक,दिन,उपस्थिति (1-5),उपस्थिति (6-8),कुल छात्र,चावल 1-5 (kg),चावल 6-8 (kg),कुल चावल (kg),कुकिंग व्यय 1-5 (₹),कुकिंग व्यय 6-8 (₹),कुल व्यय (₹),अंडा/फल वितरित,मेनू विवरण,रसोइया उपस्थिति,टिप्पणी\n")

            logs.forEach { log ->
                val totalStudents = log.primaryAttendance + log.upperPrimaryAttendance
                val cleanMenu = log.menuServed.replace(",", " - ").replace("\"", "'")
                val cleanRemarks = log.remarks.replace(",", " - ").replace("\"", "'")
                sb.append("${log.date},${log.dayOfWeek},${log.primaryAttendance},${log.upperPrimaryAttendance},$totalStudents,")
                sb.append("${String.format(Locale.US, "%.3f", log.grainPrimaryKg)},${String.format(Locale.US, "%.3f", log.grainUpperPrimaryKg)},${String.format(Locale.US, "%.3f", log.totalGrainKg)},")
                sb.append("${String.format(Locale.US, "%.2f", log.costPrimary)},${String.format(Locale.US, "%.2f", log.costUpperPrimary)},${String.format(Locale.US, "%.2f", log.totalCost)},")
                sb.append("${log.eggsDistributed},\"$cleanMenu\",${log.cooksPresent},\"$cleanRemarks\"\n")
            }

            val dateTag = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
            val fileName = "MDM_REGISTER_${profile.udiseCode}_$dateTag.csv"

            val backupDir = File(context.cacheDir, "csv_reports")
            if (!backupDir.exists()) backupDir.mkdirs()

            val file = File(backupDir, fileName)
            FileOutputStream(file).use { out ->
                // Write UTF-8 BOM so Excel opens Hindi properly
                out.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
                out.write(sb.toString().toByteArray(Charsets.UTF_8))
            }

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "MDM दैनिक पंजिका CSV रिपोर्ट: ${profile.schoolName}")
                putExtra(Intent.EXTRA_TEXT, "झारखंड MDM दैनिक पंजिका (CSV/Excel) - ${profile.schoolName} (UDISE: ${profile.udiseCode})")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "CSV / Excel रिपोर्ट शेयर करें"))
            file
        } catch (e: Exception) {
            Toast.makeText(context, "CSV बनाने में त्रुटि: ${e.message}", Toast.LENGTH_SHORT).show()
            null
        }
    }
}
