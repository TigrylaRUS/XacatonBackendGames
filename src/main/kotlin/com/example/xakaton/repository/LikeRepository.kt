package com.example.xakaton.repository

import com.example.xakaton.entity.Like
import org.springframework.data.jpa.repository.JpaRepository

interface LikeRepository : JpaRepository<Like, Long> {
    fun existsByUserNicknameAndGameId(userNickname: String, gameId: Long): Boolean

    fun findByUserNicknameAndGameId(userNickname: String, gameId: Long): Like?

    fun deleteAllByGameId(gameId: Long)
}