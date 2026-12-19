package com.example.setpokelog.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [SetLog::class, DailyBerry::class], version = 2, exportSchema = false)
abstract class SetLogDatabase : RoomDatabase() {
    abstract fun setLogDao(): SetLogDao
    abstract fun dailyBerryDao(): DailyBerryDao

    companion object {
        private val migration1To2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE set_logs ADD COLUMN koreanName TEXT")
            }
        }

        @Volatile
        private var instance: SetLogDatabase? = null

        fun getInstance(context: Context): SetLogDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SetLogDatabase::class.java,
                    "set_log.db"
                ).addMigrations(migration1To2).build().also { instance = it }
            }
        }
    }
}
