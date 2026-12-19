package com.example.setpokelog.data

import android.content.Context
import com.example.setpokelog.data.database.SetLog
import com.example.setpokelog.data.database.SetLogDatabase

class RoomDataSource(context: Context) {
    private val dao = SetLogDatabase.getInstance(context).setLogDao()

    fun getAllLogs() = dao.getAllLogs()

    suspend fun insert(log: SetLog): Long = dao.insert(log)

    suspend fun delete(log: SetLog): Int = dao.delete(log)

    suspend fun updateCaption(id: Long, caption: String): Int = dao.updateCaption(id, caption)
}
