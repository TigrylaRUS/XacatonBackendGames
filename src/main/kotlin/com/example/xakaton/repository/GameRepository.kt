package com.example.xakaton.repository

import com.example.xakaton.entity.Game
import org.springframework.data.jpa.repository.JpaRepository

interface GameRepository : JpaRepository<Game, Long> {
    fun findAllByOrderByIdDesc(): List<Game>
}