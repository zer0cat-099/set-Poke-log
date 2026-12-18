package com.example.setpokelog.data

class PokemonRepository(private val dataSource: PokemonDataSource) {
    suspend fun findPokemon(): PokemonResult {
        return dataSource.getPokemon((1..1025).random())
    }
}
