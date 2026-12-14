package com.example.xakaton.repository

import com.example.xakaton.entity.SavedGame
import org.springframework.data.jpa.repository.JpaRepository

interface SavedGameRepository : JpaRepository<SavedGame, Long> {
    fun existsByUserNicknameAndGameId(userNickname: String, gameId: Long): Boolean
    fun findByUserNicknameAndGameId(userNickname: String, gameId: Long): SavedGame?
}