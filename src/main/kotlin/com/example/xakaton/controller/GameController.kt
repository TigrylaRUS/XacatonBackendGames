package com.example.xakaton.controller

import com.example.xakaton.dto.GenerateGameRequest
import com.example.xakaton.entity.Game
import com.example.xakaton.service.GameService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/games")
class GameController(
    private val gameService: GameService
) {

    @PostMapping("/generate")
    fun generate(
        @RequestBody request: GenerateGameRequest
    ): ResponseEntity<Game> {
        val game = gameService.createGame(
            request.theme,
            request.hero,
            request.goal,
            request.authorNickname
        )
        return if (game != null) ResponseEntity.ok(game) else ResponseEntity.badRequest().build()
    }

    @GetMapping("/feed")
    fun getFeed(
        @RequestParam(required = false) userNickname: String?
    ): List<Game> = gameService.getFeed(userNickname)

    @GetMapping("/my")
    fun getMyGames(
        @RequestParam userNickname: String
    ): List<Game> = gameService.getMyGames(userNickname)

    @GetMapping("/{id}")
    fun getGameById(
        @PathVariable id: Long
    ): ResponseEntity<Game> {
        val game = gameService.getGameById(id)
        return if (game != null) ResponseEntity.ok(game) else ResponseEntity.notFound().build()
    }

    @PostMapping("/{id}/like")
    fun toggleLike(
        @PathVariable id: Long,
        @RequestParam userNickname: String
    ): ResponseEntity<Game> {
        val game = gameService.toggleLike(id, userNickname)
        return if (game != null) ResponseEntity.ok(game) else ResponseEntity.badRequest().build()
    }

    @PostMapping("/{id}/view")
    fun incrementViews(
        @PathVariable id: Long
    ): ResponseEntity<Game> {
        val game = gameService.incrementViews(id)
        return if (game != null) ResponseEntity.ok(game) else ResponseEntity.badRequest().build()
    }

    @PostMapping("/{id}/publish")
    fun publishGame(
        @PathVariable id: Long,
        @RequestParam userNickname: String
    ): ResponseEntity<Game> {
        val game = gameService.publishGame(id, userNickname)
        return if (game != null) ResponseEntity.ok(game) else ResponseEntity.notFound().build()
    }

    @PostMapping("/{id}/unpublish")
    fun unpublishGame(
        @PathVariable id: Long,
        @RequestParam userNickname: String
    ): ResponseEntity<Game> {
        val game = gameService.unpublishGame(id, userNickname)
        return if (game != null) ResponseEntity.ok(game) else ResponseEntity.notFound().build()
    }

    @DeleteMapping("/{id}")
    fun deleteGame(
        @PathVariable id: Long,
        @RequestParam userNickname: String
    ): ResponseEntity<Void> {
        val deleted = gameService.deleteGame(id, userNickname)
        return if (deleted) ResponseEntity.noContent().build() else ResponseEntity.notFound().build()
    }
}