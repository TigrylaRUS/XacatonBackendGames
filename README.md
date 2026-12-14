# XacatonBackendGames — Backend для мобильного генератора игр

Spring Boot + Kotlin + PostgreSQL + Ollama (Gemma 3 4B).

## Стек
- Kotlin, Spring Boot 4.x
- PostgreSQL 16
- Ollama (Gemma 3 4B) — генерация игр
- Groq API — опционально (модерация)
- Gradle

## Запуск

### 1. База данных (PostgreSQL)
Через Docker:
docker run -d --name xakaton-db -e POSTGRES_USER=admin -e POSTGRES_PASSWORD=password -e POSTGRES_DB=xakaton -p 5432:5432 postgres:16-alpine

Или локально (если установлен PostgreSQL):
Создай БД `xakaton`, пользователя `admin` с паролем `password`.

### 2. Ollama (нейросеть)
Установи Ollama: https://ollama.com
Скачай модель:
ollama pull gemma3:4b
Запусти:
ollama serve

### 3. Настройка application.yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/xakaton
    username: admin
    password: password
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
  jackson:
    property-naming-strategy: SNAKE_CASE

ollama:
  url: http://localhost:11434
  model: gemma3:4b

### 4. Запуск
./gradlew bootRun
Сервер будет доступен на http://localhost:8080

## Эндпоинты
- POST /api/auth/register — регистрация (nickname, password)
- POST /api/auth/login — вход
- POST /api/games/generate — генерация игры (theme, hero, goal, author_nickname)
- GET /api/games/feed?userNickname=... — общая витрина (только isPublished=true)
- GET /api/games/my?userNickname=... — личная витрина (все игры пользователя)
- POST /api/games/{id}/like?userNickname=... — лайк/убрать лайк
- POST /api/games/{id}/view — увеличить просмотр
- POST /api/games/{id}/publish — опубликовать игру
- POST /api/games/{id}/unpublish — убрать из общей витрины

## Модерация
ModerationService проверяет текст на запрещенные слова, ссылки, email, телефоны перед сохранением.
