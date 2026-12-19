package com.example.setpokelog.data

import android.content.Context
import android.database.sqlite.SQLiteException
import android.net.Uri
import com.example.setpokelog.data.database.SetLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class SetLogRepository(context: Context) {
    private val photoDataSource = PhotoDataSource(context.applicationContext)
    private val roomDataSource = RoomDataSource(context.applicationContext)

    fun getAllLogs() = roomDataSource.getAllLogs()

    suspend fun delete(log: SetLog) = withContext(Dispatchers.IO + NonCancellable) {
        check(roomDataSource.delete(log) == 1)
        photoDataSource.deleteInternalPhoto(log.photoUri)
    }

    suspend fun replacePhoto(log: SetLog, uri: Uri) = withContext(Dispatchers.IO) {
        val file = photoDataSource.copyToInternalStorage(uri)
        // DB 반영과 사본 정리 사이에 화면이 닫혀도 저장한 파일은 유지한다.
        withContext(NonCancellable) {
            try {
                val updated = log.copy(photoUri = Uri.fromFile(file).toString())
                check(roomDataSource.update(updated) == 1)
            } catch (e: Exception) {
                file.delete()
                throw e
            }
            photoDataSource.deleteInternalPhoto(log.photoUri)
        }
    }

    suspend fun save(
        photoUri: Uri,
        pokemonId: Int,
        latitude: Double,
        longitude: Double
    ): Long = withContext(Dispatchers.IO) { // DB 추가작업이므로 Coroutine의 scope 변경  엥
        val file = photoDataSource.copyToInternalStorage(photoUri)
        val log = SetLog(
            photoUri = Uri.fromFile(file).toString(),
            pokemonId = pokemonId,
            savedAt = System.currentTimeMillis(),
            latitude = latitude,
            longitude = longitude
        )
        try {
            roomDataSource.insert(log)
        } catch (e: SQLiteException) {
            file.delete()
            throw e
        }
    }
}
