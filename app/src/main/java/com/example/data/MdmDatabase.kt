package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.MdmDao
import com.example.data.model.MdmDailyLog
import com.example.data.model.RiceStockEntry
import com.example.data.model.SchoolProfile
import com.example.data.model.UserAccount

@Database(
    entities = [
        UserAccount::class,
        MdmDailyLog::class,
        RiceStockEntry::class,
        SchoolProfile::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MdmDatabase : RoomDatabase() {
    abstract fun mdmDao(): MdmDao

    companion object {
        @Volatile
        private var INSTANCE: MdmDatabase? = null

        fun getDatabase(context: Context): MdmDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MdmDatabase::class.java,
                    "jharkhand_mdm_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
