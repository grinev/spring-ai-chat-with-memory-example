package ru.grinev.dto

import java.time.Instant

data class ChatRequest(
    val message: String
)

data class ChatResponse(
    val sessionId: String,
    val message: String
)

data class ChatMessageDto(
    val role: String,
    val content: String
)

data class ChatHistoryResponse(
    val sessionId: String,
    val history: List<ChatMessageDto>
)

data class ChatSessionDto(
    val sessionId: String,
    val name: String,
    val createdAt: Instant
)

data class ErrorResponse(
    val code: String,
    val message: String
)
