package com.example.setpokelog.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SetLogDao {
    @Insert
    suspend fun insert(log: SetLog): Long

    @Query("UPDATE set_logs SET caption = :caption WHERE id = :id")
    suspend fun updateCaption(id: Long, caption: String): Int

    @Query("UPDATE set_logs SET koreanName = :name WHERE pokemonId = :pokemonId AND koreanName IS NULL")
    suspend fun fillKoreanName(pokemonId: Int, name: String)

    @Delete
    suspend fun delete(log: SetLog): Int

    @Query("SELECT * FROM set_logs ORDER BY savedAt DESC, id DESC")
    fun getAllLogs(): Flow<List<SetLog>>
}
