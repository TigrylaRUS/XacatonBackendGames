package com.example.xakaton.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class AuthResponse(
    @get:JsonProperty("access_token")
    val accessToken: String,

    @get:JsonProperty("user_id")
    val userId: String
)
