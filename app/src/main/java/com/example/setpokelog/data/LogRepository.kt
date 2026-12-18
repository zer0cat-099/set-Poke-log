package com.example.setpokelog.data

import android.content.Context
import android.net.Uri
import com.example.setpokelog.data.database.SetLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

class LogRepository(context: Context) {
    private val photoDataSource = PhotoDataSource(context.applicationContext)
    private val roomDataSource = RoomDataSource(context.applicationContext)

    suspend fun save(
        photoUri: Uri,
        pokemonId: Int,
        latitude: Double,
        longitude: Double
    ): Long = withContext(Dispatchers.IO) {
        val file = photoDataSource.copyToInternalStorage(photoUri)
        try {
            ensureActive()
            val log = SetLog(
                photoUri = Uri.fromFile(file).toString(),
                pokemonId = pokemonId,
                savedAt = System.currentTimeMillis(),
                latitude = latitude,
                longitude = longitude
            )
            // INSERT 직후 취소되어 이미 저장한 사진을 삭제하지 않도록 한다.
            withContext(NonCancellable) { roomDataSource.insert(log) }
        } catch (e: Exception) {
            file.delete()
            throw e
        }
    }
}
