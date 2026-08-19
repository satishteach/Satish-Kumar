package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MdmDatabase
import com.example.data.model.MdmDailyLog
import com.example.data.model.RiceStockEntry
import com.example.data.model.SchoolProfile
import com.example.data.repository.MdmRepository
import com.example.model.DailyCalculationResult
import com.example.model.JharkhandMdmConstants
import com.example.model.MdmReportFormatter
import com.example.model.MonthlyMdmSummary
import com.example.model.WeeklyMenuItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MdmViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MdmRepository

    init {
        val db = MdmDatabase.getDatabase(application)
        repository = MdmRepository(db.mdmDao())
        seedInitialDataIfEmpty()
    }

    // --- Date State ---
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val dayFormat = SimpleDateFormat("EEEE", Locale.US)
    private val monthFormat = SimpleDateFormat("yyyy-MM", Locale.US)

    private val _selectedDate = MutableStateFlow(dateFormat.format(Date()))
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _selectedMonthPrefix = MutableStateFlow(monthFormat.format(Date()))
    val selectedMonthPrefix: StateFlow<String> = _selectedMonthPrefix.asStateFlow()

    // --- Inputs for Selected Date ---
    private val _primaryAttendanceInput = MutableStateFlow("65")
    val primaryAttendanceInput: StateFlow<String> = _primaryAttendanceInput.asStateFlow()

    private val _upperPrimaryAttendanceInput = MutableStateFlow("42")
    val upperPrimaryAttendanceInput: StateFlow<String> = _upperPrimaryAttendanceInput.asStateFlow()

    private val _eggCountInput = MutableStateFlow("107")
    val eggCountInput: StateFlow<String> = _eggCountInput.asStateFlow()

    private val _remarksInput = MutableStateFlow("")
    val remarksInput: StateFlow<String> = _remarksInput.asStateFlow()

    private val _cooksPresent = MutableStateFlow(2)
    val cooksPresent: StateFlow<Int> = _cooksPresent.asStateFlow()

    // --- Feedback / Snackbars ---
    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    fun clearUserMessage() {
        _userMessage.value = null
    }

    // --- School Profile Flow ---
    val schoolProfile: StateFlow<SchoolProfile> = repository.schoolProfile
        .map { it ?: SchoolProfile() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SchoolProfile()
        )

    // --- Day of Week & Menu Item for Selected Date ---
    val currentMenuItem: StateFlow<WeeklyMenuItem> = _selectedDate.map { dateStr ->
        computeMenuItemForDate(dateStr)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = computeMenuItemForDate(_selectedDate.value)
    )

    // --- Existing Saved Log for Selected Date ---
    @OptIn(ExperimentalCoroutinesApi::class)
    val savedLogForSelectedDate: StateFlow<MdmDailyLog?> = _selectedDate.flatMapLatest { date ->
        repository.getLogByDate(date)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // --- Live Dynamic Calculation Result ---
    val liveCalculation: StateFlow<DailyCalculationResult> = combine(
        _primaryAttendanceInput,
        _upperPrimaryAttendanceInput,
        _eggCountInput,
        schoolProfile
    ) { pStr, upStr, eggStr, profile ->
        val p = pStr.toIntOrNull() ?: 0
        val up = upStr.toIntOrNull() ?: 0
        val egg = eggStr.toIntOrNull() ?: 0
        DailyCalculationResult.calculate(p, up, egg, profile)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DailyCalculationResult.calculate(65, 42, 107, SchoolProfile())
    )

    // --- Monthly Logs & Stock Receipts Flow ---
    @OptIn(ExperimentalCoroutinesApi::class)
    val monthlyLogs: StateFlow<List<MdmDailyLog>> = _selectedMonthPrefix.flatMapLatest { monthPrefix ->
        repository.getLogsForMonth("$monthPrefix%")
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val monthlyStockReceipts: StateFlow<List<RiceStockEntry>> = _selectedMonthPrefix.flatMapLatest { monthPrefix ->
        repository.getRiceStockForMonth("$monthPrefix%")
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Monthly Summary Aggregation ---
    val monthlySummary: StateFlow<MonthlyMdmSummary> = combine(
        _selectedMonthPrefix,
        monthlyLogs,
        monthlyStockReceipts,
        schoolProfile
    ) { monthPrefix, logs, stockEntries, profile ->
        val (year, monthNum) = if (monthPrefix.contains("-")) {
            val p = monthPrefix.split("-")
            p[0] to p[1]
        } else {
            "2026" to "08"
        }
        val monthNames = arrayOf(
            "January (जनवरी)", "February (फरवरी)", "March (मार्च)",
            "April (अप्रैल)", "May (मई)", "June (जून)",
            "July (जुलाई)", "August (अगस्त)", "September (सितम्बर)",
            "October (अक्टूबर)", "November (नवम्बर)", "December (दिसम्बर)"
        )
        val mIdx = (monthNum.toIntOrNull() ?: 8) - 1
        val mName = if (mIdx in 0..11) monthNames[mIdx] else "August (अगस्त)"

        MdmReportFormatter.computeMonthlySummary(
            monthName = mName,
            year = year,
            monthPrefix = monthPrefix,
            logs = logs,
            stockReceipts = stockEntries,
            initialOpeningStock = profile.initialOpeningStockKg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MdmReportFormatter.computeMonthlySummary("August (अगस्त)", "2026", "2026-08", emptyList(), emptyList(), 150.0)
    )

    // --- Total Rice Stock Ledger & Current Balance ---
    val allLogs: StateFlow<List<MdmDailyLog>> = repository.allDailyLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allStockEntries: StateFlow<List<RiceStockEntry>> = repository.allRiceStockEntries.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val currentTotalClosingStockKg: StateFlow<Double> = combine(
        schoolProfile,
        allStockEntries,
        allLogs
    ) { profile, receipts, logs ->
        val totalReceived = receipts.sumOf { it.quantityKg }
        val totalConsumed = logs.sumOf { it.totalRiceKg }
        (profile.initialOpeningStockKg + totalReceived - totalConsumed).coerceAtLeast(0.0)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 150.0
    )

    // --- Action Methods ---

    fun setDate(newDate: String) {
        _selectedDate.value = newDate
        val prefix = if (newDate.length >= 7) newDate.substring(0, 7) else _selectedMonthPrefix.value
        _selectedMonthPrefix.value = prefix

        viewModelScope.launch {
            val existing = repository.getLogByDateOnce(newDate)
            if (existing != null) {
                _primaryAttendanceInput.value = existing.primaryAttendance.toString()
                _upperPrimaryAttendanceInput.value = existing.upperPrimaryAttendance.toString()
                _eggCountInput.value = existing.eggsDistributed.toString()
                _remarksInput.value = existing.remarks
                _cooksPresent.value = existing.cooksPresent
            } else {
                // Pre-fill with reasonable defaults
                val menuItem = computeMenuItemForDate(newDate)
                val p = _primaryAttendanceInput.value.toIntOrNull() ?: 65
                val up = _upperPrimaryAttendanceInput.value.toIntOrNull() ?: 42
                if (menuItem.hasEggOrFruit) {
                    _eggCountInput.value = (p + up).toString()
                } else {
                    _eggCountInput.value = "0"
                }
            }
        }
    }

    fun setMonthPrefix(year: Int, month1Indexed: Int) {
        val mStr = if (month1Indexed < 10) "0$month1Indexed" else "$month1Indexed"
        _selectedMonthPrefix.value = "$year-$mStr"
    }

    fun changeDateByDays(offset: Int) {
        try {
            val current = dateFormat.parse(_selectedDate.value) ?: Date()
            val cal = Calendar.getInstance().apply {
                time = current
                add(Calendar.DAY_OF_YEAR, offset)
            }
            setDate(dateFormat.format(cal.time))
        } catch (e: Exception) {
            // Ignore
        }
    }

    fun onPrimaryAttendanceChanged(value: String) {
        val clean = value.filter { it.isDigit() }
        _primaryAttendanceInput.value = clean
        updateEggDefaultIfApplicable(clean, _upperPrimaryAttendanceInput.value)
    }

    fun onUpperPrimaryAttendanceChanged(value: String) {
        val clean = value.filter { it.isDigit() }
        _upperPrimaryAttendanceInput.value = clean
        updateEggDefaultIfApplicable(_primaryAttendanceInput.value, clean)
    }

    private fun updateEggDefaultIfApplicable(pStr: String, upStr: String) {
        val menuItem = computeMenuItemForDate(_selectedDate.value)
        if (menuItem.hasEggOrFruit) {
            val p = pStr.toIntOrNull() ?: 0
            val up = upStr.toIntOrNull() ?: 0
            _eggCountInput.value = (p + up).toString()
        }
    }

    fun onEggCountChanged(value: String) {
        _eggCountInput.value = value.filter { it.isDigit() }
    }

    fun onRemarksChanged(value: String) {
        _remarksInput.value = value
    }

    fun onCooksPresentChanged(value: Int) {
        _cooksPresent.value = value.coerceIn(0, 10)
    }

    fun adjustPrimaryAttendance(delta: Int) {
        val current = _primaryAttendanceInput.value.toIntOrNull() ?: 0
        val next = (current + delta).coerceAtLeast(0)
        onPrimaryAttendanceChanged(next.toString())
    }

    fun adjustUpperPrimaryAttendance(delta: Int) {
        val current = _upperPrimaryAttendanceInput.value.toIntOrNull() ?: 0
        val next = (current + delta).coerceAtLeast(0)
        onUpperPrimaryAttendanceChanged(next.toString())
    }

    fun adjustEggCount(delta: Int) {
        val current = _eggCountInput.value.toIntOrNull() ?: 0
        val next = (current + delta).coerceAtLeast(0)
        _eggCountInput.value = next.toString()
    }

    fun saveCurrentDayLog() {
        viewModelScope.launch {
            val pCount = _primaryAttendanceInput.value.toIntOrNull() ?: 0
            val upCount = _upperPrimaryAttendanceInput.value.toIntOrNull() ?: 0
            val eggCount = _eggCountInput.value.toIntOrNull() ?: 0
            val profile = schoolProfile.value
            val calc = DailyCalculationResult.calculate(pCount, upCount, eggCount, profile)
            val menuItem = computeMenuItemForDate(_selectedDate.value)

            val existing = repository.getLogByDateOnce(_selectedDate.value)
            val log = MdmDailyLog(
                id = existing?.id ?: 0,
                date = _selectedDate.value,
                dayOfWeek = menuItem.dayOfWeek,
                primaryAttendance = pCount,
                upperPrimaryAttendance = upCount,
                eggsDistributed = eggCount,
                menuServed = menuItem.menuTitleHindi,
                ricePrimaryKg = calc.ricePrimaryKg,
                riceUpperPrimaryKg = calc.riceUpperPrimaryKg,
                totalRiceKg = calc.totalRiceKg,
                cookingCostPrimary = calc.cookingCostPrimary,
                cookingCostUpperPrimary = calc.cookingCostUpperPrimary,
                eggCost = calc.eggCost,
                totalCookingCost = calc.totalCookingCost,
                cooksPresent = _cooksPresent.value,
                remarks = _remarksInput.value,
                timestamp = System.currentTimeMillis()
            )

            repository.saveDailyLog(log)
            _userMessage.value = "दिनांक ${_selectedDate.value} का MDM विवरण सफलतापूर्वक सुरक्षित हुआ!"
        }
    }

    fun deleteLog(log: MdmDailyLog) {
        viewModelScope.launch {
            repository.deleteDailyLog(log)
            _userMessage.value = "${log.date} का रिकॉर्ड हटा दिया गया।"
        }
    }

    fun addRiceStockReceipt(
        quantityKg: Double,
        challanNo: String,
        supplier: String,
        notes: String,
        date: String = _selectedDate.value
    ) {
        viewModelScope.launch {
            val entry = RiceStockEntry(
                date = date,
                type = "RECEIVED",
                quantityKg = quantityKg,
                challanNo = challanNo,
                supplier = supplier.ifBlank { "FCI / Block Godown (प्रखंड खाद्यान्न)" },
                notes = notes,
                timestamp = System.currentTimeMillis()
            )
            repository.saveRiceStock(entry)
            _userMessage.value = "चावल प्राप्ति ($quantityKg kg) स्टॉक में दर्ज हुई!"
        }
    }

    fun deleteRiceStockEntry(entry: RiceStockEntry) {
        viewModelScope.launch {
            repository.deleteRiceStock(entry)
            _userMessage.value = "स्टॉक प्रविष्टि हटाई गई।"
        }
    }

    fun updateSchoolProfile(updated: SchoolProfile) {
        viewModelScope.launch {
            repository.saveSchoolProfile(updated)
            _userMessage.value = "विद्यालय प्रोफाइल एवं दरें सफलतापूर्वक अपडेट हुईं!"
        }
    }

    private fun computeMenuItemForDate(dateStr: String): WeeklyMenuItem {
        return try {
            val parsed = dateFormat.parse(dateStr)
            val cal = Calendar.getInstance().apply {
                if (parsed != null) time = parsed
            }
            val dayName = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> "MONDAY"
                Calendar.TUESDAY -> "TUESDAY"
                Calendar.WEDNESDAY -> "WEDNESDAY"
                Calendar.THURSDAY -> "THURSDAY"
                Calendar.FRIDAY -> "FRIDAY"
                Calendar.SATURDAY -> "SATURDAY"
                Calendar.SUNDAY -> "SUNDAY"
                else -> "MONDAY"
            }
            JharkhandMdmConstants.getMenuItemForDay(dayName)
        } catch (e: Exception) {
            JharkhandMdmConstants.WEEKLY_MENU["MONDAY"]!!
        }
    }

    private fun seedInitialDataIfEmpty() {
        viewModelScope.launch {
            val count = repository.getLogsCount()
            if (count == 0) {
                // Initialize default School Profile
                val profile = SchoolProfile(
                    schoolName = "रा. उ. म. वि. नामकुम (Govt. UMS Namkum)",
                    udiseCode = "20010101234",
                    district = "Ranchi (राँची)",
                    block = "Namkum (नामकुम)",
                    cluster = "Sankul-01",
                    category = "COMPOSITE",
                    headmasterName = "श्री रमेश कुमार (Prabhari HM)",
                    mobileNumber = "9876543210",
                    enrolledPrimary = 110,
                    enrolledUpperPrimary = 75,
                    rateCookingPrimary = 5.45,
                    rateCookingUpperPrimary = 8.17,
                    rateRicePrimaryGrams = 100.0,
                    rateRiceUpperPrimaryGrams = 150.0,
                    rateEggPerUnit = 6.00,
                    initialOpeningStockKg = 250.0
                )
                repository.saveSchoolProfile(profile)

                // Add an initial stock inward entry
                val todayStr = dateFormat.format(Date())
                val initialStockEntry = RiceStockEntry(
                    date = todayStr.substring(0, 8) + "01",
                    type = "RECEIVED",
                    quantityKg = 300.0,
                    challanNo = "JH-MDM-CH/2026/894",
                    supplier = "FCI Godown Ranchi",
                    notes = "Monthly Quota Rice Allotment (अगस्त कोटा चावल)"
                )
                repository.saveRiceStock(initialStockEntry)

                // Generate recent 10-12 days of sample data so that reports and calculations are immediately visible
                val cal = Calendar.getInstance()
                val dayOffsets = listOf(0, -1, -2, -3, -4, -5, -7, -8, -9, -10, -11, -12)
                for (offset in dayOffsets) {
                    val entryCal = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, offset)
                    }
                    // Skip Sundays
                    if (entryCal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) continue

                    val dStr = dateFormat.format(entryCal.time)
                    val mItem = computeMenuItemForDate(dStr)
                    val pAtt = (60..78).random()
                    val upAtt = (38..52).random()
                    val eggCnt = if (mItem.hasEggOrFruit) (pAtt + upAtt) else 0
                    val calc = DailyCalculationResult.calculate(pAtt, upAtt, eggCnt, profile)

                    val log = MdmDailyLog(
                        date = dStr,
                        dayOfWeek = mItem.dayOfWeek,
                        primaryAttendance = pAtt,
                        upperPrimaryAttendance = upAtt,
                        eggsDistributed = eggCnt,
                        menuServed = mItem.menuTitleHindi,
                        ricePrimaryKg = calc.ricePrimaryKg,
                        riceUpperPrimaryKg = calc.riceUpperPrimaryKg,
                        totalRiceKg = calc.totalRiceKg,
                        cookingCostPrimary = calc.cookingCostPrimary,
                        cookingCostUpperPrimary = calc.cookingCostUpperPrimary,
                        eggCost = calc.eggCost,
                        totalCookingCost = calc.totalCookingCost,
                        cooksPresent = 2,
                        remarks = if (mItem.hasEggOrFruit) "अंडा वितरण सुचारू रूप से हुआ" else "भोजन संतोषजनक रहा",
                        timestamp = entryCal.timeInMillis
                    )
                    repository.saveDailyLog(log)
                }
            }
        }
    }
}
