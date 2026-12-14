package com.example.xakaton.dto

data class GenerateGameRequest(
    val theme: String,
    val hero: String, // <-- Новое
    val goal: String,
    val authorNickname: String
)

data class GameResponse(
    val id: Long,
    val title: String,
    val authorNickname: String,
    val gameDataJson: String,
    val isPublished: Boolean,
    val likesCount: Int,
    val viewsCount: Int,
    val isLikedByMe: Boolean = false // <-- Новое
)