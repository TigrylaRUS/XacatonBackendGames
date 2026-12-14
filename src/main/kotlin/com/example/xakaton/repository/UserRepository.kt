package com.example.xakaton.repository

import com.example.xakaton.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface UserRepository : JpaRepository<User, Long> {
    fun findByNickname(nickname: String): Optional<User>
}