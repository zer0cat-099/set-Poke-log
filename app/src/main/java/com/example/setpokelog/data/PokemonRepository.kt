package com.example.setpokelog.data

import com.example.setpokelog.network.ApiResult

class PokemonRepository(private val dataSource: PokemonDataSource) {
    suspend fun findPokemon(): ApiResult<Root> {
        // 갸악 랜덤이다
        return dataSource.getPokemon((1..1025).random())
    }
}
