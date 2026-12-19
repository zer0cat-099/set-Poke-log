package com.example.setpokelog.data

import com.example.setpokelog.network.ApiResult
import com.example.setpokelog.network.PokeApiService
import kotlinx.coroutines.CancellationException
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

class PokemonDataSource(baseUrl: String) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .callTimeout(30, TimeUnit.SECONDS)
        .build()

    private val service by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PokeApiService::class.java)
    }

    suspend fun getKoreanName(id: Int): String? = try {
        service.getSpecies(id).koreanName()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

    suspend fun getPokemon(id: Int): ApiResult<Root> {
        return try {
            val response = service.getPokemon(id)
            val pokemon = response.body()
            when {
                !response.isSuccessful -> ApiResult.HttpError(response.code())
                pokemon == null || pokemon.id != id || pokemon.name.isNullOrBlank() ||
                    pokemon.sprites.imageUrl.isNullOrBlank() -> ApiResult.EmptyBody
                else -> ApiResult.Success(pokemon)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            ApiResult.NetworkError
        } catch (e: Exception) {
            ApiResult.UnexpectedError(e)
        }
    }
}
