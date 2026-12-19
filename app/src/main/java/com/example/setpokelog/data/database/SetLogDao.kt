package com.example.setpokelog.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SetLogDao {
    @Insert
    suspend fun insert(log: SetLog): Long

    @Update
    suspend fun update(log: SetLog): Int

    @Delete
    suspend fun delete(log: SetLog): Int

    @Query("SELECT * FROM set_logs ORDER BY savedAt DESC, id DESC")
    fun getAllLogs(): Flow<List<SetLog>>
}
