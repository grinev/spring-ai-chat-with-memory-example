package ru.grinev.repository

import ru.grinev.model.ChatSession

interface ChatSessionRepository {
    fun save(chatSession: ChatSession): ChatSession
    fun findById(sessionId: String): ChatSession?
    fun findAll(): List<ChatSession>
    fun deleteById(sessionId: String): Boolean
    fun existsById(sessionId: String): Boolean
}
