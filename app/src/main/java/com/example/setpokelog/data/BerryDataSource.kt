package com.example.setpokelog.data

import com.example.setpokelog.network.PokeApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.io.IOException

class BerryDataSource(private val filesDir: File, private val service: PokeApiService) {
    constructor(filesDir: File, baseUrl: String) : this(
        filesDir,
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PokeApiService::class.java)
    )

    suspend fun getImage(berry: BerryCandidate): File = withContext(Dispatchers.IO) {
        val image = File(filesDir, "${berry.sprite}-berry.png")
        if (image.length() > 0) return@withContext image

        val imageUrl = service.getBerryItem(berry.sprite)?.sprites?.imageUrl
        if (imageUrl.isNullOrBlank()) throw IOException("열매 이미지 주소가 없습니다.")

        try {
            service.getBerryImage(imageUrl).byteStream().use { input ->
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
