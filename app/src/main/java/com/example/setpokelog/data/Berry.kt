package com.example.setpokelog.data

import com.google.gson.annotations.SerializedName

data class BerryItem(val sprites: ItemSprites?)
data class ItemSprites(@SerializedName("default") val imageUrl: String?)

data class BerryCandidate(
    val id: Int,
    val sprite: String,
    val name: String,
    val description: String
)

val berryCandidates = listOf(
    BerryCandidate(1, "cheri", "버치열매", "열정적으로 움직이는 날"),
    BerryCandidate(3, "pecha", "복슝열매", "여독으로부터 벗어나는 날"),
    BerryCandidate(8, "persim", "시몬열매", "정신 똑바로 차리는 날"),
    BerryCandidate(10, "sitrus", "자뭉열매", "다시 일어서서 힘내는 날"),
    BerryCandidate(5, "aspear", "배리열매", "시린 하루를 녹이는 날"),
    BerryCandidate(9, "lum", "리샘열매", "모든게 잘 될 것 같은 날"),
    BerryCandidate(4, "rawst", "복분열매", "진정하고 열을 식히는 날"),
    BerryCandidate(2, "chesto", "유루열매", "잠들지 않고 깨어있는 날"),
    BerryCandidate(59, "starf", "스타열매", "오늘 하나 특출나는 날"),
    BerryCandidate(60, "enigma", "의문열매", "알 수 없는 일들이 가득한 날")
)
