package com.example.setpokelog.data

import android.content.Context
import android.database.sqlite.SQLiteException
import android.net.Uri
import com.example.setpokelog.data.database.SetLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SetLogRepository(context: Context) {
    private val photoDataSource = PhotoDataSource(context.applicationContext)
    private val roomDataSource = RoomDataSource(context.applicationContext)

    fun getAllLogs() = roomDataSource.getAllLogs()

    suspend fun updateReview(id: Long, review: String): Boolean =
        roomDataSource.updateReview(id, review.trim()) == 1

    suspend fun save(
        photoUri: Uri,
        pokemonId: Int,
        latitude: Double,
        longitude: Double,
        review: String
    ): Long = withContext(Dispatchers.IO) { // DB 추가작업이므로 Coroutine의 scope 변경  엥
        val file = photoDataSource.copyToInternalStorage(photoUri)
        val log = SetLog(
            photoUri = Uri.fromFile(file).toString(),
            pokemonId = pokemonId,
            savedAt = System.currentTimeMillis(),
            latitude = latitude,
            longitude = longitude,
            review = review.trim()
        )
        try {
            roomDataSource.insert(log)
        } catch (e: SQLiteException) {
            file.delete()
            throw e
        }
    }
}
