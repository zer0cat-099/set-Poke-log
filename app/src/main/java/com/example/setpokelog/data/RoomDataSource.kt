package com.example.setpokelog.data

import android.content.Context
import com.example.setpokelog.data.database.DailyBerry
import com.example.setpokelog.data.database.SetLog
import com.example.setpokelog.data.database.SetLogDatabase

class RoomDataSource(context: Context) {
    private val database = SetLogDatabase.getInstance(context)
    private val dao = database.setLogDao()
    private val berryDao = database.dailyBerryDao()

    fun getDailyBerries() = berryDao.getDailyBerries()

    suspend fun saveDailyBerry(berry: DailyBerry) = berryDao.save(berry)

    fun getAllLogs() = dao.getAllLogs()

    suspend fun insert(log: SetLog): Long = dao.insert(log)

    suspend fun delete(log: SetLog): Int = dao.delete(log)

    suspend fun fillKoreanName(pokemonId: Int, name: String) =
        dao.fillKoreanName(pokemonId, name)

    suspend fun updateCaption(id: Long, caption: String): Int = dao.updateCaption(id, caption)
}
