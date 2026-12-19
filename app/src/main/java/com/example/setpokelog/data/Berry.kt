package com.example.setpokelog.data

import com.google.gson.annotations.SerializedName

data class Berry(val id: Int, val item: NamedResource)
data class NamedResource(val name: String)

data class BerryItem(
    val names: List<ItemName>,
    @SerializedName("flavor_text_entries") val descriptions: List<ItemDescription>,
    val sprites: ItemSprites
)

data class ItemName(val name: String, val language: NamedResource)
data class ItemDescription(val text: String, val language: NamedResource)
data class ItemSprites(@SerializedName("default") val imageUrl: String)

data class BerryCandidate(
    val id: Int,
    val name: String,
    val description: String,
    val imageUrl: String
)
