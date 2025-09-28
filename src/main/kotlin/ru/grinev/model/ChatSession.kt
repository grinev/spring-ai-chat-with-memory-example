package ru.grinev.model

import java.time.Instant

data class ChatSession(
    val sessionId: String,
    val name: String,
    val createdAt: Instant
)
