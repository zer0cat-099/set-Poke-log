package com.example.setpokelog.network

import com.example.setpokelog.data.Root
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface PokeApiService {
    @GET("pokemon/{id}")
    suspend fun getPokemon(@Path("id") id: Int): Response<Root>

    @GET("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/items/{name}-berry.png")
    suspend fun getBerryImage(@Path("name") name: String): ResponseBody
}
