package com.example.setpokelog.data.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "set_logs")
data class SetLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val photoUri: String,
    val pokemonId: Int,
    val koreanName: String?,
    val savedAt: Long,
    val latitude: Double,
    val longitude: Double,
    @ColumnInfo(defaultValue = "''") val caption: String = ""
)
