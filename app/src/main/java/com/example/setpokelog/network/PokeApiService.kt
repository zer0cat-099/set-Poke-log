package com.example.setpokelog.network

import com.example.setpokelog.data.Berry
import com.example.setpokelog.data.BerryItem
import com.example.setpokelog.data.Root
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface PokeApiService {
    @GET("pokemon/{id}")
    suspend fun getPokemon(@Path("id") id: Int): Response<Root>

    @GET("berry/{id}")
    suspend fun getBerry(@Path("id") id: Int): Berry

    @GET("item/{name}")
    suspend fun getBerryItem(@Path("name") name: String): BerryItem
}
