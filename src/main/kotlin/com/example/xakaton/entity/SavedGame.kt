package com.example.xakaton.entity

import jakarta.persistence.*

@Entity
@Table(name = "saved_games", uniqueConstraints = [
    UniqueConstraint(columnNames = ["user_nickname", "game_id"])
])
data class SavedGame(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(name = "user_nickname", nullable = false)
    val userNickname: String,

    @Column(name = "game_id", nullable = false)
    val gameId: Long
)