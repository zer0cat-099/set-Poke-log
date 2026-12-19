package com.example.setpokelog.network

import com.example.setpokelog.data.BerryItem
import com.example.setpokelog.data.Root
import com.example.setpokelog.data.Species
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Url

interface PokeApiService {
    @GET("pokemon/{id}")
    suspend fun getPokemon(@Path("id") id: Int): Response<Root>

    @GET("pokemon-species/{id}")
    suspend fun getSpecies(@Path("id") id: Int): Species

    @GET("item/{name}-berry")
    suspend fun getBerryItem(@Path("name") name: String): BerryItem?

    @GET
    suspend fun getBerryImage(@Url url: String): ResponseBody
}
