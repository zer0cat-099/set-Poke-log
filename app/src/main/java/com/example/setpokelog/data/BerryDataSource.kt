package com.example.setpokelog.data

import com.example.setpokelog.network.PokeApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class BerryDataSource(baseUrl: String) {
    private val service by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PokeApiService::class.java)
    }

    suspend fun getBerry(id: Int) = service.getBerry(id)
    suspend fun getItem(name: String) = service.getBerryItem(name)
}
