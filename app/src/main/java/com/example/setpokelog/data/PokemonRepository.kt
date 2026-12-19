package com.example.setpokelog.data

import com.example.setpokelog.network.ApiResult

class PokemonRepository(private val dataSource: PokemonDataSource) {
    suspend fun getPokemon(id: Int): ApiResult<Root> = dataSource.getPokemon(id)

    suspend fun findPokemon(): ApiResult<Root> {
        return dataSource.getPokemon((1..1025).random())
    }
}
