package ru.grinev.repository

import org.springframework.stereotype.Repository
import ru.grinev.model.ChatSession
import java.util.concurrent.ConcurrentHashMap

@Repository
class InMemoryChatSessionRepository : ChatSessionRepository {

    private val storage = ConcurrentHashMap<String, ChatSession>()

    override fun save(chatSession: ChatSession): ChatSession {
        storage[chatSession.sessionId] = chatSession
        return chatSession
    }

    override fun findById(sessionId: String): ChatSession? {
        return storage[sessionId]
    }

    override fun findAll(): List<ChatSession> {
        return storage.values.sortedByDescending { it.createdAt }
    }

    override fun deleteById(sessionId: String): Boolean {
        return storage.remove(sessionId) != null
    }

    override fun existsById(sessionId: String): Boolean {
        return storage.containsKey(sessionId)
    }
}
