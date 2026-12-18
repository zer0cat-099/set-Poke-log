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
)
