package com.example.xakaton.service

import com.example.xakaton.dto.AuthRequest
import com.example.xakaton.dto.AuthResponse
import com.example.xakaton.entity.User
import com.example.xakaton.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class AuthService(private val userRepository: UserRepository) {

    fun register(request: AuthRequest): AuthResponse {
        // Меняем request.nickname на request.username
        if (userRepository.findByNickname(request.username).isPresent) {
            throw IllegalArgumentException("Никнейм уже занят")
        }

        val user = userRepository.save(User(nickname = request.username, password = request.password))
        val token = "fake_token_${user.id}_${System.currentTimeMillis()}"
        return AuthResponse(accessToken = token, userId = user.id.toString()) // Обновили конструктор
    }

    fun login(request: AuthRequest): AuthResponse {
        val user = userRepository.findByNickname(request.username) // Меняем здесь
            .orElseThrow { IllegalArgumentException("Пользователь не найден") }

        if (user.password != request.password) {
            throw IllegalArgumentException("Неверный пароль")
        }

        val token = "fake_token_${user.id}_${System.currentTimeMillis()}"
        return AuthResponse(accessToken = token, userId = user.id.toString()) // Обновили конструктор
    }
}