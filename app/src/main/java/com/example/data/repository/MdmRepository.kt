package com.example.data.repository

import com.example.data.dao.MdmDao
import com.example.data.model.MdmDailyLog
import com.example.data.model.RiceStockEntry
import com.example.data.model.SchoolProfile
import kotlinx.coroutines.flow.Flow

class MdmRepository(private val dao: MdmDao) {

    val allDailyLogs: Flow<List<MdmDailyLog>> = dao.getAllDailyLogs()
    val allRiceStockEntries: Flow<List<RiceStockEntry>> = dao.getAllRiceStockEntries()
    val schoolProfile: Flow<SchoolProfile?> = dao.getSchoolProfile()

    fun getLogsForMonth(monthPrefix: String): Flow<List<MdmDailyLog>> {
        return dao.getLogsForMonth(monthPrefix)
    }

    fun getRiceStockForMonth(monthPrefix: String): Flow<List<RiceStockEntry>> {
        return dao.getRiceStockForMonth(monthPrefix)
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

    suspend fun saveRiceStock(entry: RiceStockEntry): Long {
        return dao.insertRiceStock(entry)
    }

    suspend fun deleteRiceStock(entry: RiceStockEntry) {
        dao.deleteRiceStock(entry)
    }

    suspend fun getSchoolProfileOnce(): SchoolProfile? {
        return dao.getSchoolProfileOnce()
    }

    suspend fun saveSchoolProfile(profile: SchoolProfile) {
        dao.insertOrUpdateProfile(profile)
    }

    suspend fun getLogsCount(): Int {
        return dao.getLogsCount()
    }
}
