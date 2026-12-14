package com.example.xakaton.entity

import jakarta.persistence.*

@Entity
@Table(name = "likes", uniqueConstraints = [
    UniqueConstraint(columnNames = ["user_nickname", "game_id"])
])
data class Like(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(name = "user_nickname", nullable = false)
    val userNickname: String,

    @Column(name = "game_id", nullable = false)
    val gameId: Long
)