package com.example.xakaton.entity

import jakarta.persistence.*

@Entity
@Table(name = "games")
data class Game(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val title: String,
    val authorNickname: String,
    @Column(columnDefinition = "TEXT")
    val gameDataJson: String,
    val isPublished: Boolean = true,
    val likesCount: Int = 0,
    val viewsCount: Int = 0,

    @Column(columnDefinition = "TEXT")
    val heroImageUrl: String? = null,
    @Column(columnDefinition = "TEXT")
    val bgImageUrl: String? = null,
    @Column(columnDefinition = "TEXT")
    val coinImageUrl: String? = null,

    @Transient
    val isLikedByMe: Boolean = false
)
