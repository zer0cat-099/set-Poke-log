package com.example.setpokelog.data

import com.google.gson.annotations.SerializedName

data class Root(
    val id: Int,
    val name: String,
    val sprites: Sprites,
)

data class Sprites(
    @SerializedName("front_default")
    val imageUrl: String?,
    val other: OtherSprites?,
)

data class OtherSprites(@SerializedName("official-artwork") val artwork: Artwork?)
data class Artwork(@SerializedName("front_default") val url: String?)
data class NamedResource(val name: String)
data class Species(val names: List<LocalizedName>) {
    fun koreanName() = names.firstOrNull { it.language.name == "ko" }?.name?.takeIf { it.isNotBlank() }
}
data class LocalizedName(val name: String, val language: NamedResource)
