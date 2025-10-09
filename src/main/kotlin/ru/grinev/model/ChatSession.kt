package ru.grinev.model

import jakarta.persistence.Entity
import jakarta.persistence.Id
import java.time.Instant

@Entity
data class ChatSession(
    @Id
    val sessionId: String,
    val name: String,
    val createdAt: Instant
)
