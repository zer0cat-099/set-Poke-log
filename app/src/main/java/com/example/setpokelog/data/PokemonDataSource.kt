package com.example.setpokelog.data

import com.example.setpokelog.network.PokeApiService
import kotlinx.coroutines.CancellationException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException

class PokemonDataSource {
    private val service by lazy {
        Retrofit.Builder()
            .baseUrl("https://pokeapi.co/api/v2/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PokeApiService::class.java)
    }

    suspend fun getPokemon(id: Int): PokemonResult {
        return try {
            val response = service.getPokemon(id)
            val pokemon = response.body()
            when {
                !response.isSuccessful -> PokemonResult.HttpError
                pokemon == null || pokemon.id != id || pokemon.name.isNullOrBlank() ||
                    pokemon.sprites.imageUrl.isNullOrBlank() -> PokemonResult.EmptyBody
                else -> PokemonResult.Success(pokemon)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            PokemonResult.NetworkError
        } catch (_: Exception) {
            PokemonResult.UnexpectedError
        }
    }
}
