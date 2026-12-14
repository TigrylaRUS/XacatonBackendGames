package com.example.xakaton.integration

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class OllamaClient(
    @Value("\${ollama.url:http://localhost:11434}") private val ollamaUrl: String,
    @Value("\${ollama.model:gemma3:4b}") private val modelName: String
) {
    private val restClient = RestClient.builder().build()

    data class OllamaRequest(
        val model: String,
        val messages: List<Message>,
        val stream: Boolean = false,
        val format: String? = "json",
        val options: Map<String, Any>? = null   // НОВОЕ: параметры генерации
    )
    data class Message(val role: String, val content: String)
    data class OllamaResponse(val choices: List<Choice>)
    data class Choice(val message: Message)

    fun generateGameJson(theme: String, hero: String, goal: String): String {
        val prompt = """
            Ты — генератор уровней для 2D-топ-даун арены (как Battle City / Hotline Miami).
            Тема: "$theme", герой: "$hero", цель: "$goal".
            Ответь СТРОГО валидным JSON без markdown, без пояснений.

            СХЕМА JSON:
            {
              "title": "Название игры",
              "theme": "$theme",
              "description": "Краткое описание",
              "scenes": [
                {
                  "id": 1,
                  "sceneText": "Короткое описание сцены (1-2 предложения)",
                  "grid": [
                    "SSSSSSSSSSSSSSSSSSSS",
                    "SP...B.....B.....BES",
                    "S.BB.B.SSS.B.BBBB..S",
                    "S.B..B.S...B.B......S",
                    "S.B..B.S.BBB.B.BBBB.S",
                    "S....B.S.B...B....B.S",
                    "SBBBBB.S.B.BBB.BB.B.S",
                    "S......S.B...B....B.S",
                    "S.WWWW.S.BBBBB.BBBB.S",
                    "S.W..............B..S",
                    "S.W..BBBB.BBBB...B..S",
                    "S....B.........B....S",
                    "S....B..G......B..E.S",
                    "S....B.........B....S",
                    "SSSSSSSSSSSFSSSSSSSSS"
                  ],
                  "playerStart": {"x": 1, "y": 1},
                  "playerSprite": "hero",
                  "playerColor": "#2E86AB",
                  "playerWeapon": "pistol",
                  "playerHp": 5,
                  "playerArmor": 0,
                  "playerSpeed": 4.0,
                  "textureTheme": "city",
                  "objective": "kill_all",
                  "objectiveTimeLimit": 0,
                  "objectiveCount": 0,
                  "enemies": [
                    {"x": 10, "y": 6, "hp": 3, "maxHp": 3, "weapon": "pistol", "damage": 1, "speed": 2.0, "ricochet": 0, "aiType": "patrol", "patrolRadius": 80, "detectionRadius": 300, "shootCooldown": 1.5, "dropsItem": "", "color": "#D62828", "canFly": false, "invulnerable": false}
                  ],
                  "bosses": [],
                  "gates": [
                    {"x": 10, "y": 12, "width": 1, "height": 1, "opensWhen": "kill_all", "requiredKey": "", "timer": 0, "lockedColor": "#8B4513", "unlockedColor": "#06D6A0", "isSecret": false}
                  ],
                  "items": [
                    {"x": 3, "y": 5, "type": "key", "name": "gold_key", "value": 1, "weapon": "", "color": "#F9C74F", "disappearOnPickup": true}
                  ],
                  "interactiveItems": [
                    {"x": 5, "y": 5, "type": "chest", "name": "chest_1", "interactType": "open", "opensGateId": -1, "givesItem": "gold_key", "message": "Сундук открыт!", "color": "#F9C74F", "oneTime": true},
                    {"x": 15, "y": 5, "type": "lever", "name": "lever_1", "interactType": "activate", "opensGateId": 0, "givesItem": "", "message": "Рычаг активирован!", "color": "#EF476F", "oneTime": true},
                    {"x": 8, "y": 13, "type": "npc", "name": "old_man", "interactType": "talk", "opensGateId": -1, "givesItem": "", "message": "Иди к воротам!", "color": "#4A90E2", "oneTime": false}
                  ],
                  "traps": [
                    {"x": 7, "y": 9, "type": "spike", "damage": 1, "cooldown": 1.0, "width": 1, "height": 1, "color": "#EF476F", "isActive": true}
                  ],
                  "movableBlocks": [],
                  "zones": [],
                  "spawners": [],
                  "decorations": [
                    {"x": 5, "y": 2, "type": "torch", "color": "#FFD166"}
                  ],
                  "triggers": [
                    {"x": 10, "y": 13, "event": "open_gate", "targetId": 0, "message": "Ворота открыты!", "once": true}
                  ],
                  "dialogue": [
                    {"speaker": "Герой", "text": "Пора начинать.", "sceneAt": 1}
                  ],
                  "gravityScale": 1.0,
                  "ambientLight": 1.0,
                  "musicTrack": "battle",
                  "weather": "none"
                }
              ]
            }

            ПРАВИЛА:
            - Ровно 3 сцены.
            - Каждая сцена — сетка ровно 20 символов в ширину и 15 строк в высоту.
            - Символы сетки: S=сталь, B=кирпич, W=вода, .=пусто, P=спавн игрока, E=спавн врага, F=база/флаг, G=ворота, K=ключ, H=аптечка, C=монета.
            - Внешние стены — 'S' (сталь). Внутри — коридоры шириной 2-3 клетки.
            - Игрок (P) — в левом верхнем углу (строка 1, колонка 1).
            - База (F) — внизу по центру (строка 14, колонка 10).
            - 1–3 врага 'E' в сетке + массив enemies с 2–4 врагами.
            - Враги: weapon = pistol/laser/melee/shotgun; aiType = patrol/chaser/turret/coward/ambush.
            - Оружие: pistol (1 урон, без рикошета), laser (2 урона, 2 рикошета), melee (3 урона), shotgun (1 урон, 3 пули).
            - objective: "kill_all", "collect_keys", "interact", "reach_flag", "survive", "defend_base".
            - Ворота (gates): opensWhen = "kill_all" / "collect_all" / "key" / "timer" / "interact".
            - Предметы (items): key, health, coin, armor, weapon.
            - Уровень должен быть проходим: не замуровывай игрока, оставляй проходы к врагам и финишу.

            === СПРАЙТ ГЕРОЯ (playerSprite) ===
            Выбери по смыслу темы и героя:
            - "cat" — если герой кот/котёнок/животное
            - "robot" — если робот/киборг/машина
            - "knight" — если рыцарь/воин/страж
            - "ninja" — если ниндзя/вор/ассасин
            - "wizard" — если волшебник/маг/чародей
            - "alien" — если инопланетянин/пришелец/монстр
            - "pirate" — если пират/моряк/разбойник
            - "hero" — по умолчанию (человек)
            Также подбери playerColor (HEX), подходящий герою:
            - кот — "#F4A261", робот — "#C0C0C0", рыцарь — "#D4D4D4", ниндзя — "#2D2D2D", волшебник — "#6A4C93", инопланетянин — "#06D6A0", пират — "#8B4513", герой — "#2E86AB".

            === ТЕМА ТЕКСТУР (textureTheme) ===
            Выбери под тему игры:
            - "city" — город, улицы, современность
            - "medieval" — средневековье, замки, деревни
            - "space" — космос, станции, планеты
            - "forest" — лес, природа, джунгли
            - "underwater" — подводный мир, океан
            - "desert" — пустыня, пески

            === ИНТЕРАКТИВНЫЕ ПРЕДМЕТЫ (interactiveItems) ===
            Если цель — исследование (не убийство), добавь 2–4 интерактивных предмета:
            - "chest" — сундук (interactType = "open", givesItem = "gold_key" или другой ключ/предмет)
            - "lever" — рычаг (interactType = "activate", opensGateId = id ворот, которые открыть)
            - "button" — кнопка (interactType = "activate", opensGateId = id ворот)
            - "npc" — NPC (interactType = "talk", message = "Что сказать игроку")
            - "door" — дверь (interactType = "open", opensGateId = id ворот)
            - "altar" — алтарь (interactType = "activate", opensGateId = id ворот)
            Для сундука/рычага/кнопки oneTime = true, для NPC — false.

            === ЦЕЛЬ БЕЗ ВРАГОВ ===
            Если цель — "найти клад", "открыть сундук", "поговорить с NPC":
            - enemies = [] (пустой массив!), в сетке не ставь 'E'
            - objective = "interact"
            - interactiveItems: 1-3 предмета (сундук, рычаг, NPC)
            - gates: 1 ворота с opensWhen = "interact" (открываются, когда все предметы использованы)
            - враги не нужны, игрок просто исследует и взаимодействует.

            === ЦЕЛЬ С ВРАГАМИ ===
            Если цель — "победить врагов", "убить всех":
            - enemies: 2–4 врага
            - objective = "kill_all"
            - gates: 1 ворота с opensWhen = "kill_all"
            - interactiveItems: [] (пустой массив, если не нужны)
        """.trimIndent()

        return try {
            val fullUrl = if (ollamaUrl.endsWith("/v1")) {
                "$ollamaUrl/chat/completions"
            } else {
                "$ollamaUrl/v1/chat/completions"
            }

            val request = OllamaRequest(
                model = modelName,
                messages = listOf(Message("user", prompt)),
                format = "json",
                options = mapOf(
                    "num_predict" to 4096,     // лимит токенов на ответ (увеличили с 2048)
                    "num_ctx" to 8192,          // размер контекста (промпт + ответ)
                    "temperature" to 0.7
                )
            )

            val response = restClient.post()
                .uri(fullUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(OllamaResponse::class.java)

            val json = response?.choices?.firstOrNull()?.message?.content ?: "{}"
            json.replace("```json", "").replace("```", "").trim()
        } catch (e: Exception) {
            println(">>> [OLLAMA ERROR] ${e.message}")
            """{"title": "Ошибка", "scenes": []}"""
        }
    }
}