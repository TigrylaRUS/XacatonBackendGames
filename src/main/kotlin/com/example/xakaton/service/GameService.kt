package com.example.xakaton.service

import com.example.xakaton.entity.Game
import com.example.xakaton.entity.Like
import com.example.xakaton.integration.OllamaClient
import com.example.xakaton.repository.GameRepository
import com.example.xakaton.repository.LikeRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.net.URLEncoder

@Service
class GameService(
    private val gameRepository: GameRepository,
    private val likeRepository: LikeRepository,
    private val ollamaClient: OllamaClient,
    private val moderationService: ModerationService
) {

    fun createGame(theme: String, hero: String, goal: String, authorNickname: String): Game? {
        println(">>> [START] Генерация для темы: $theme")

        // === МОДЕРАЦИЯ ===
        if (!moderationService.validate(theme) ||
            !moderationService.validate(hero) ||
            !moderationService.validate(goal)
        ) {
            println(">>> [MODERATION] Текст не прошёл проверку — генерация отменена.")
            return null
        }

        // === ГЕНЕРАЦИЯ ===
        val json = ollamaClient.generateGameJson(theme, hero, goal)
        if (json == "{}" || json.contains("Ошибка")) {
            println(">>> [ERROR] Ollama вернула пустой или ошибочный JSON.")
            return null
        }

        // === СОХРАНЕНИЕ ===
        val game = Game(
            title = "Игра: $theme",
            authorNickname = authorNickname,
            gameDataJson = json,
            isPublished = false
        )

        val savedGame = gameRepository.save(game)
        println(">>> [SAVED] Игра сохранена с ID: ${savedGame.id}")
        return savedGame
    }

    fun getGameById(id: Long): Game? {
        return gameRepository.findById(id).orElse(null)
    }

    fun getFeed(userNickname: String?): List<Game> {
        return gameRepository.findAllByOrderByIdDesc()
            .filter { it.isPublished }
            .map { game ->
                val isLiked = if (userNickname != null) {
                    likeRepository.existsByUserNicknameAndGameId(userNickname, game.id)
                } else false
                game.copy(isLikedByMe = isLiked)
            }
    }

    fun getMyGames(userNickname: String): List<Game> {
        return gameRepository.findAllByOrderByIdDesc()
            .filter { it.authorNickname == userNickname }
    }

    fun toggleLike(gameId: Long, userNickname: String): Game? {
        val game = gameRepository.findById(gameId).orElse(null) ?: return null
        val existingLike = likeRepository.findByUserNicknameAndGameId(userNickname, gameId)

        return if (existingLike != null) {
            likeRepository.delete(existingLike)
            val updated = game.copy(likesCount = maxOf(0, game.likesCount - 1))
            gameRepository.save(updated)
        } else {
            likeRepository.save(Like(userNickname = userNickname, gameId = gameId))
            val updated = game.copy(likesCount = game.likesCount + 1)
            gameRepository.save(updated)
        }
    }

    fun incrementViews(gameId: Long): Game? {
        val game = gameRepository.findById(gameId).orElse(null) ?: return null
        val updated = game.copy(viewsCount = game.viewsCount + 1)
        return gameRepository.save(updated)
    }

    fun publishGame(gameId: Long, userNickname: String): Game? {
        val game = gameRepository.findById(gameId).orElse(null) ?: return null
        if (game.authorNickname != userNickname) return null
        val updated = game.copy(isPublished = true)
        return gameRepository.save(updated)
    }

    fun unpublishGame(gameId: Long, userNickname: String): Game? {
        val game = gameRepository.findById(gameId).orElse(null) ?: return null
        if (game.authorNickname != userNickname) return null
        val updated = game.copy(isPublished = false)
        return gameRepository.save(updated)
    }

    @Transactional
    fun deleteGame(gameId: Long, userNickname: String): Boolean {
        val game = gameRepository.findById(gameId).orElse(null) ?: return false
        if (game.authorNickname != userNickname) return false
        likeRepository.deleteAllByGameId(gameId)
        gameRepository.delete(game)
        return true
    }
}