package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.MdmDailyLog
import com.example.data.model.RiceStockEntry
import com.example.data.model.SchoolProfile
import com.example.data.model.UserAccount
import kotlinx.coroutines.flow.Flow

@Dao
interface MdmDao {
    // --- User Accounts (Login & Signup) ---
    @Query("SELECT * FROM user_accounts WHERE udiseCode = :udise OR mobileNumber = :mobile LIMIT 1")
    suspend fun findUserByUdiseOrMobile(udise: String, mobile: String): UserAccount?

    @Query("SELECT * FROM user_accounts WHERE (udiseCode = :identifier OR mobileNumber = :identifier) AND passwordHash = :password LIMIT 1")
    suspend fun loginUser(identifier: String, password: String): UserAccount?

    @Query("SELECT * FROM user_accounts ORDER BY id DESC LIMIT 1")
    suspend fun getLatestUser(): UserAccount?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserAccount): Long

    // --- Daily Logs ---
    @Query("SELECT * FROM daily_mdm_logs ORDER BY date ASC")
    fun getAllDailyLogs(): Flow<List<MdmDailyLog>>

    @Query("SELECT * FROM daily_mdm_logs ORDER BY date ASC")
    suspend fun getAllDailyLogsOnce(): List<MdmDailyLog>

    @Query("SELECT * FROM daily_mdm_logs WHERE date LIKE :monthPrefix ORDER BY date ASC")
    fun getLogsForMonth(monthPrefix: String): Flow<List<MdmDailyLog>>

    @Query("SELECT * FROM daily_mdm_logs WHERE date LIKE :monthPrefix ORDER BY date ASC")
    suspend fun getLogsForMonthOnce(monthPrefix: String): List<MdmDailyLog>

    @Query("SELECT * FROM daily_mdm_logs WHERE date = :date LIMIT 1")
    fun getLogByDate(date: String): Flow<MdmDailyLog?>

    @Query("SELECT * FROM daily_mdm_logs WHERE date = :date LIMIT 1")
    suspend fun getLogByDateOnce(date: String): MdmDailyLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateLog(log: MdmDailyLog): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllDailyLogs(logs: List<MdmDailyLog>)

    @Delete
    suspend fun deleteLog(log: MdmDailyLog)

    @Query("DELETE FROM daily_mdm_logs WHERE date = :date")
    suspend fun deleteLogByDate(date: String)

    @Query("SELECT COUNT(*) FROM daily_mdm_logs")
    suspend fun getLogsCount(): Int

    // --- Rice Stock Entries ---
    @Query("SELECT * FROM rice_stock_entries ORDER BY date DESC, id DESC")
    fun getAllRiceStockEntries(): Flow<List<RiceStockEntry>>

    @Query("SELECT * FROM rice_stock_entries ORDER BY date ASC, id ASC")
    suspend fun getAllRiceStockEntriesOnce(): List<RiceStockEntry>

    @Query("SELECT * FROM rice_stock_entries WHERE date LIKE :monthPrefix ORDER BY date ASC")
    fun getRiceStockForMonth(monthPrefix: String): Flow<List<RiceStockEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRiceStock(entry: RiceStockEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllRiceStocks(entries: List<RiceStockEntry>)

    @Delete
    suspend fun deleteRiceStock(entry: RiceStockEntry)

    // --- School Profile ---
    @Query("SELECT * FROM school_profile WHERE id = 1 LIMIT 1")
    fun getSchoolProfile(): Flow<SchoolProfile?>

    @Query("SELECT * FROM school_profile WHERE id = 1 LIMIT 1")
    suspend fun getSchoolProfileOnce(): SchoolProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: SchoolProfile)
}
