package com.example.setpokelog.data

import com.example.setpokelog.network.PokeApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import java.io.File
import java.io.IOException

class BerryDataSource(private val filesDir: File, private val service: PokeApiService) {
    constructor(filesDir: File, baseUrl: String) : this(
        filesDir, Retrofit.Builder().baseUrl(baseUrl).build().create(PokeApiService::class.java)
    )

    suspend fun getImage(berry: BerryCandidate): File = withContext(Dispatchers.IO) {
        val image = File(filesDir, "${berry.sprite}-berry.png")
        if (image.length() > 0) return@withContext image

        val bytes = service.getBerryImage(berry.sprite).use { it.bytes() }
        val signature = byteArrayOf(-119, 80, 78, 71, 13, 10, 26, 10)
        if (!bytes.copyOf(signature.size).contentEquals(signature)) {
            throw IOException("Invalid berry PNG")
        }
        val temp = File.createTempFile(berry.sprite, ".tmp", filesDir)
        try {
            temp.writeBytes(bytes)
            if (!temp.renameTo(image)) throw IOException("Cannot save ${image.name}")
            image
        } finally {
            temp.delete()
        }
    }
}
