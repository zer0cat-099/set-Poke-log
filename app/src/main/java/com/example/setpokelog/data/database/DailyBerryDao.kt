package com.example.setpokelog.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyBerryDao {
    @Query("SELECT * FROM daily_berries")
    fun getDailyBerries(): Flow<List<DailyBerry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(berry: DailyBerry)
}
