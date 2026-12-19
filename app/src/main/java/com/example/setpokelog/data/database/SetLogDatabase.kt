package com.example.setpokelog.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SetLog::class, DailyBerry::class], version = 1, exportSchema = false)
abstract class SetLogDatabase : RoomDatabase() {
    abstract fun setLogDao(): SetLogDao
    abstract fun dailyBerryDao(): DailyBerryDao

    companion object {
        @Volatile
        private var instance: SetLogDatabase? = null

        fun getInstance(context: Context): SetLogDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SetLogDatabase::class.java,
                    "set_log.db"
                ).build().also { instance = it }
            }
        }
    }
}
