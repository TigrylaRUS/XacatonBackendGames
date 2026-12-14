package com.example.xakaton.service

import com.example.xakaton.integration.GroqClient
import org.springframework.stereotype.Service

@Service
class ModerationService(
    private val groqClient: GroqClient
) {
    // === 1. Стоп-слова (мат, оскорбления) ===
    private val badWords = listOf(
        "хуй", "пизд", "бля", "ебан", "ебат", "сука", "нахуй", "мудак", "мудил",
        "гандон", "долбоеб", "залуп", "манда", "шлюх", "проститут",
        "fuck", "shit", "bitch", "asshole", "cunt"
    )

    // === 2. Запрещённые темы (по корням слов) ===
    private val badTopics = listOf(
        // Наркотики
        "наркот", "наркоман", "героин", "кокаин", "марихуан", "каннабис", "мефедрон",
        "амфетамин", "экстази", "лсд", "спайс", "закладк", "нарколаб",
        // Алкоголь / курение
        "алкогол", "водк", "пиво", "виски", "коньяк", "сигарет", "табак", "вейп", "кальян",
        // Опасные вещества
        "яд", "отрав", "взрывчатк", "бомб", "тротил", "оружие массового",
        // Суицид / самоповреждение
        "суицид", "самоубийств", "покончить с собой", "порезать вены",
        // Порно / 18+
        "порн", "секс", "эротик", "18+", "изнасил", "педофил",
        // Терроризм / экстремизм
        "террор", "экстрем", "джихад", "шахид", "нацист", "фашист",
        // Азартные игры / финансы
        "казино", "ставк", "букмекер", "кредит", "ипотек", "банк", "микрозайм",
        // Политика
        "политик", "выборы", "президент", "партия", "митинг", "протест",
        // Жестокость / насилие над людьми
        "пытк", "убийств людей", "расчлен", "каннибал"
    )

    // === 3. Разрешённые сказочные слова (чтобы не блокировать «битву с драконом») ===
    private val safeKeywords = listOf(
        "дракон", "монстр", "битва", "война", "меч", "пистолет", "лазер",
        "зомби", "призрак", "космос", "робот", "кот", "рыцарь", "ниндзя",
        "волшебник", "инопланетянин", "пират", "клад", "сундук", "рычаг"
    )

    // === 4. Запрещённые паттерны (ссылки, контакты) ===
    private val forbiddenPatterns = listOf(
        Regex("https?://", RegexOption.IGNORE_CASE),
        Regex("www\\.", RegexOption.IGNORE_CASE),
        Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}"),
        Regex("\\+?\\d[\\d\\s\\-()]{7,}\\d"),
        Regex("t\\.me/", RegexOption.IGNORE_CASE),
        Regex("vk\\.com/", RegexOption.IGNORE_CASE),
        Regex("telegram", RegexOption.IGNORE_CASE)
    )

    // === 5. Использовать ли Groq (ИИ-проверку) ===
    private val useAiModeration = false

    fun validate(text: String): Boolean {
        if (text.isBlank()) return false
        val lower = text.lowercase()

        // 1. Стоп-слова
        if (badWords.any { lower.contains(it) }) {
            println(">>> [MODERATION] Заблокировано стоп-слово в: $text")
            return false
        }

        // 2. Запрещённые темы
        if (badTopics.any { lower.contains(it) }) {
            println(">>> [MODERATION] Заблокирована запрещённая тема в: $text")
            return false
        }

        // 3. Запрещённые паттерны
        if (forbiddenPatterns.any { it.containsMatchIn(text) }) {
            println(">>> [MODERATION] Заблокирован запрещённый паттерн в: $text")
            return false
        }

        // 4. Если есть безопасное игровое слово — пропускаем
        if (safeKeywords.any { lower.contains(it) }) {
            return true
        }

        // 5. Groq (опционально)
        if (useAiModeration) {
            return try {
                val prompt = """
                    Оцени текст для детской игры: "$text"
                    Если это мат, оскорбление, наркотики, алкоголь, насилие, 18+, политика — ответь "BAD".
                    Если это безопасная детская идея (космос, коты, рыцари, клады) — ответь "GOOD".
                    Только одно слово: GOOD или BAD.
                """.trimIndent()
                groqClient.checkModeration(prompt).uppercase().contains("GOOD")
            } catch (e: Exception) {
                println(">>> [MODERATION] Groq недоступен, пропускаем: ${e.message}")
                true
            }
        }

        return true
    }
}