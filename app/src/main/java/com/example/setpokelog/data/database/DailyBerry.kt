package com.example.setpokelog.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_berries")
data class DailyBerry(
    @PrimaryKey val date: String,
    val berryId: Int
)
