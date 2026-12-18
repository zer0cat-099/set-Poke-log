package com.example.setpokelog.data

import com.google.gson.annotations.SerializedName

data class Pokemon(val id: Int, val name: String, val sprites: Sprites)

data class Sprites(@SerializedName("front_default") val imageUrl: String?)

sealed interface PokemonResult {
    data class Success(val pokemon: Pokemon) : PokemonResult
    object HttpError : PokemonResult
    object EmptyBody : PokemonResult
    object NetworkError : PokemonResult
    object UnexpectedError : PokemonResult
}
