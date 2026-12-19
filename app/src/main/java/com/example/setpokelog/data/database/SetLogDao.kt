package com.example.setpokelog.data.database

import androidx.room.Dao
import androidx.room.Insert

@Dao
interface SetLogDao {
    @Insert
    suspend fun insert(log: SetLog): Long
}
