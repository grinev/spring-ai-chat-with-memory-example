package ru.grinev.service

import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.memory.ChatMemory
import org.springframework.ai.chat.messages.Message
import org.springframework.stereotype.Service
import ru.grinev.dto.ChatResponse
import ru.grinev.model.ChatSession
import ru.grinev.repository.ChatSessionRepository
import ru.grinev.service.exception.SessionNotFoundException
import java.time.Instant
import java.util.UUID

@Service
class ChatService(
    private val chatClient: ChatClient,
    private val chatMemory: ChatMemory,
    private val chatSessionRepository: ChatSessionRepository
) {

    fun sendMessageToNewChat(userMessage: String): ChatResponse {
        val conversationId = UUID.randomUUID().toString()
        val sessionName = when {
            userMessage.length <= 16 -> userMessage
            else -> userMessage.take(16)
        }
        chatSessionRepository.save(
            ChatSession(
                sessionId = conversationId,
                name = sessionName,
                createdAt = Instant.now()
            )
        )
        return sendMessage(conversationId, userMessage)
    }

    fun sendMessage(conversationId: String, userMessage: String): ChatResponse {
        if (!chatSessionRepository.existsById(conversationId)) {
            throw SessionNotFoundException(conversationId)
        }
        val response = chatClient.prompt()
            .system("You are a friendly assistant. respond concisely and to the point.")
            .user(userMessage)
            .advisors { it.param(ChatMemory.CONVERSATION_ID, conversationId) }
            .call()

        return ChatResponse(conversationId, response.content() ?: "")
    }

    fun getChatHistory(conversationId: String): List<Message> {
        if (!chatSessionRepository.existsById(conversationId)) {
            throw SessionNotFoundException(conversationId)
        }
        return chatMemory.get(conversationId)
    }

    fun getSessions(): List<ChatSession> {
        return chatSessionRepository.findAll()
    }

    fun deleteSession(conversationId: String) {
        val deleted = chatSessionRepository.deleteById(conversationId)
        if (!deleted) {
            throw SessionNotFoundException(conversationId)
        }
        chatMemory.clear(conversationId)
    }
}