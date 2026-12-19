package com.example.setpokelog.data

import com.google.gson.annotations.SerializedName

data class Root(
    val id: Int,
    val name: String,
    val sprites: Sprites,
    val types: List<TypeSlot>?,
)

data class Sprites(
    @SerializedName("front_default")
    val imageUrl: String?,
    val other: OtherSprites?,
)

data class OtherSprites(@SerializedName("official-artwork") val artwork: Artwork?)
data class Artwork(@SerializedName("front_default") val url: String?)
data class TypeSlot(val type: NamedResource)
data class NamedResource(val name: String)
data class Species(val names: List<LocalizedName>) {
    fun koreanName() = names.firstOrNull { it.language.name == "ko" }?.name?.takeIf { it.isNotBlank() }
}
data class LocalizedName(val name: String, val language: NamedResource)

private val typeNames = mapOf(
    "normal" to "노말", "fire" to "불꽃", "water" to "물", "grass" to "풀",
    "electric" to "전기", "ice" to "얼음", "fighting" to "격투", "poison" to "독",
    "ground" to "땅", "flying" to "비행", "psychic" to "에스퍼", "bug" to "벌레",
    "rock" to "바위", "ghost" to "고스트", "dragon" to "드래곤", "dark" to "악",
    "steel" to "강철", "fairy" to "페어리"
)

fun Root.description(): String {
    val number = "No. " + id.toString().padStart(3, '0')
    val labels = types.orEmpty().joinToString(" / ") { typeNames[it.type.name] ?: it.type.name }
    return if (labels.isEmpty()) number else "$number · $labels"
}
