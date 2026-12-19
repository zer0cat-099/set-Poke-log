package com.example.setpokelog.data

import com.example.setpokelog.network.ApiResult

class PokemonRepository(private val dataSource: PokemonDataSource) {
    suspend fun getPokemon(id: Int): ApiResult<Root> = dataSource.getPokemon(id)

    suspend fun getKoreanName(id: Int) = dataSource.getKoreanName(id)

    suspend fun findPokemon(previousId: Int?): ApiResult<Root> {
        return dataSource.getPokemon(matchCandidates(previousId).random())
    }
}

internal fun matchCandidates(previousId: Int?) = (1..1025).filterNot { it == previousId }
