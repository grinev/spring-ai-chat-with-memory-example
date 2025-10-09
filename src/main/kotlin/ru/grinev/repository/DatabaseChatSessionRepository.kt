package ru.grinev.repository

import org.springframework.context.annotation.Primary
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Repository
import ru.grinev.model.ChatSession

@Repository
class DatabaseChatSessionRepository(
    private val jpaRepository: JpaChatSessionRepository
) : ChatSessionRepository {

    override fun save(chatSession: ChatSession): ChatSession {
        return jpaRepository.save(chatSession)
    }

    override fun findById(sessionId: String): ChatSession? {
        return jpaRepository.findById(sessionId).orElse(null)
    }

    override fun findAll(): List<ChatSession> {
        return jpaRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
    }

    override fun deleteById(sessionId: String): Boolean {
        return if (jpaRepository.existsById(sessionId)) {
            jpaRepository.deleteById(sessionId)
            true
        } else {
            false
        }
    }

    override fun existsById(sessionId: String): Boolean {
        return jpaRepository.existsById(sessionId)
    }
}