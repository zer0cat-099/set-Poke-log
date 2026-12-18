package com.example.setpokelog

import android.net.Uri
import androidx.room.Room
import com.example.setpokelog.data.LogRepository
import com.example.setpokelog.data.database.SetLogDatabase
import java.io.File
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.SQLiteMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class LogRepositoryTest {
    @Test
    fun reopenSavedPhoto() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val repository = LogRepository(context)
        val source = File(context.cacheDir, "photo.jpg")
        val bitmap = android.graphics.Bitmap.createBitmap(2, 2, android.graphics.Bitmap.Config.ARGB_8888)
        source.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, it) }
        val bytes = source.readBytes()
        val start = System.currentTimeMillis()
        val id = repository.save(Uri.fromFile(source), 25, 37.5, 127.1)
        val end = System.currentTimeMillis()
        assertTrue(source.delete())

        try {
            repository.save(Uri.fromFile(source), 7, 37.5, 127.1)
            fail("Missing input should fail")
        } catch (_: IOException) {
            assertEquals(1, File(context.filesDir, "images").listFiles()?.size)
        }

        SetLogDatabase.getInstance(context).close()
        val reopened = Room.databaseBuilder(context, SetLogDatabase::class.java, "set_log.db")
            .allowMainThreadQueries().build()
        try {
            reopened.openHelper.readableDatabase.query("SELECT * FROM set_logs").use { rows ->
                assertEquals(1, rows.count)
                assertTrue(rows.moveToFirst())
                assertEquals(id, rows.getLong(rows.getColumnIndexOrThrow("id")))
                assertEquals(25, rows.getInt(rows.getColumnIndexOrThrow("pokemonId")))
                assertTrue(rows.getLong(rows.getColumnIndexOrThrow("savedAt")) in start..end)
                assertEquals(37.5, rows.getDouble(rows.getColumnIndexOrThrow("latitude")), 0.0)
                assertEquals(127.1, rows.getDouble(rows.getColumnIndexOrThrow("longitude")), 0.0)
                val uri = Uri.parse(rows.getString(rows.getColumnIndexOrThrow("photoUri")))
                val stored = context.contentResolver.openInputStream(uri)!!.use { it.readBytes() }
                assertArrayEquals(bytes, stored)
                assertNotNull(android.graphics.BitmapFactory.decodeByteArray(stored, 0, stored.size))
            }
        } finally {
            reopened.close()
        }
    }
}
