package com.example.setpokelog.data

import com.example.setpokelog.network.PokeApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import java.io.File

class BerryDataSource(private val filesDir: File, private val service: PokeApiService) {
    constructor(filesDir: File, baseUrl: String) : this(
        filesDir, Retrofit.Builder().baseUrl(baseUrl).build().create(PokeApiService::class.java)
    )

    suspend fun getImage(berry: BerryCandidate): File = withContext(Dispatchers.IO) {
        val image = File(filesDir, "${berry.sprite}-berry.png")
        if (image.length() > 0) return@withContext image

        try {
            service.getBerryImage(berry.sprite).byteStream().use { input ->
                image.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            image
        } catch (e: Throwable) {
            image.delete()
            throw e
        }
    }
}
