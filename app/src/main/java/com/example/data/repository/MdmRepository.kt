package com.example.data.repository

import com.example.data.dao.MdmDao
import com.example.data.model.MdmDailyLog
import com.example.data.model.RiceStockEntry
import com.example.data.model.SchoolProfile
import com.example.data.model.UserAccount
import kotlinx.coroutines.flow.Flow

class MdmRepository(private val dao: MdmDao) {

    val allDailyLogs: Flow<List<MdmDailyLog>> = dao.getAllDailyLogs()
    val allRiceStockEntries: Flow<List<RiceStockEntry>> = dao.getAllRiceStockEntries()
    val schoolProfile: Flow<SchoolProfile?> = dao.getSchoolProfile()

    // Auth methods
    suspend fun registerUser(user: UserAccount): Long {
        return dao.insertUser(user)
    }

    suspend fun loginUser(identifier: String, password: String): UserAccount? {
        return dao.loginUser(identifier, password)
    }

    suspend fun findUser(udise: String, mobile: String): UserAccount? {
        return dao.findUserByUdiseOrMobile(udise, mobile)
    }

    suspend fun getLatestUser(): UserAccount? {
        return dao.getLatestUser()
    }

    // Daily Logs
    fun getLogsForMonth(monthPrefix: String): Flow<List<MdmDailyLog>> {
        return dao.getLogsForMonth(monthPrefix)
    }

    suspend fun getLogsForMonthOnce(monthPrefix: String): List<MdmDailyLog> {
        return dao.getLogsForMonthOnce(monthPrefix)
    }

    suspend fun getAllDailyLogsOnce(): List<MdmDailyLog> {
        return dao.getAllDailyLogsOnce()
    }

    fun getLogByDate(date: String): Flow<MdmDailyLog?> {
        return dao.getLogByDate(date)
    }

    suspend fun getLogByDateOnce(date: String): MdmDailyLog? {
        return dao.getLogByDateOnce(date)
    }

    suspend fun saveDailyLog(log: MdmDailyLog): Long {
        return dao.insertOrUpdateLog(log)
    }

    suspend fun deleteDailyLog(log: MdmDailyLog) {
        dao.deleteLog(log)
    }

    suspend fun deleteDailyLogByDate(date: String) {
        dao.deleteLogByDate(date)
    }

    // Rice Stock
    fun getRiceStockForMonth(monthPrefix: String): Flow<List<RiceStockEntry>> {
        return dao.getRiceStockForMonth(monthPrefix)
    }

    suspend fun getAllRiceStockEntriesOnce(): List<RiceStockEntry> {
        return dao.getAllRiceStockEntriesOnce()
    }

    suspend fun saveRiceStock(entry: RiceStockEntry): Long {
        return dao.insertRiceStock(entry)
    }

    suspend fun deleteRiceStock(entry: RiceStockEntry) {
        dao.deleteRiceStock(entry)
    }

    // School Profile
    suspend fun getSchoolProfileOnce(): SchoolProfile? {
        return dao.getSchoolProfileOnce()
    }

    suspend fun saveSchoolProfile(profile: SchoolProfile) {
        dao.insertOrUpdateProfile(profile)
    }

    suspend fun getLogsCount(): Int {
        return dao.getLogsCount()
    }

    // Full Restore / Import
    suspend fun restoreAllData(
        profile: SchoolProfile?,
        logs: List<MdmDailyLog>,
        stocks: List<RiceStockEntry>
    ) {
        if (profile != null) {
            dao.insertOrUpdateProfile(profile)
        }
        if (logs.isNotEmpty()) {
            dao.insertAllDailyLogs(logs)
        }
        if (stocks.isNotEmpty()) {
            dao.insertAllRiceStocks(stocks)
        }
    }
}
