package com.example.setpokelog.data

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException

class PhotoDataSource(private val context: Context) {
    fun createTempImageUri(): Uri {
        val dir = File(context.cacheDir, "images").apply { mkdirs() }
        val file = File(dir, "IMG_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun copyToInternalStorage(uri: Uri): File {
        val dir = File(context.filesDir, "images").apply { mkdirs() }
        val file = File.createTempFile("IMG_", ".img", dir)
        try {
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IOException("사진을 열 수 없습니다.")
            val size = input.use { source ->
                file.outputStream().use { output -> source.copyTo(output) }
            }
            if (size == 0L) throw IOException("사진 파일이 비어 있습니다.")
            return file
        } catch (e: Exception) {
            file.delete()
            throw e
        }
    }
}
