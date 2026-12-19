package com.example.setpokelog.data

import android.content.Context
import android.database.sqlite.SQLiteException
import android.net.Uri
import com.example.setpokelog.data.database.DailyBerry
import com.example.setpokelog.data.database.SetLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SetLogRepository(context: Context) {
    private val photoDataSource = PhotoDataSource(context.applicationContext)
    private val roomDataSource = RoomDataSource(context.applicationContext)

    fun getAllLogs() = roomDataSource.getAllLogs()

    fun getDailyBerries() = roomDataSource.getDailyBerries()

    suspend fun saveDailyBerry(date: String, berryId: Int) =
        roomDataSource.saveDailyBerry(DailyBerry(date, berryId))

    suspend fun delete(log: SetLog) = withContext(Dispatchers.IO) {
        check(roomDataSource.delete(log) == 1)
        photoDataSource.deleteInternalPhoto(log.photoUri)
    }

    suspend fun fillKoreanName(pokemonId: Int, name: String) =
        roomDataSource.fillKoreanName(pokemonId, name)

    suspend fun updateCaption(id: Long, caption: String): Boolean =
        roomDataSource.updateCaption(id, caption.trim()) == 1

    suspend fun save(
        photoUri: Uri,
        pokemonId: Int,
        koreanName: String,
        latitude: Double,
        longitude: Double,
        caption: String
    ): Long = withContext(Dispatchers.IO) { // DB 추가작업이므로 Coroutine의 scope 변경  엥
        val file = photoDataSource.copyToInternalStorage(photoUri)
        val log = SetLog(
            photoUri = Uri.fromFile(file).toString(),
            pokemonId = pokemonId,
            koreanName = koreanName,
            savedAt = System.currentTimeMillis(),
            latitude = latitude,
            longitude = longitude,
            caption = caption.trim()
        )
        try {
            roomDataSource.insert(log)
        } catch (e: SQLiteException) {
            file.delete()
            throw e
        }
    }
}
