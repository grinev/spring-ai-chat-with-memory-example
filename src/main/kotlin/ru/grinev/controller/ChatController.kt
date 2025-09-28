package ru.grinev.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.grinev.dto.ChatRequest
import ru.grinev.dto.ChatResponse
import ru.grinev.dto.ChatHistoryResponse
import ru.grinev.dto.ChatMessageDto
import ru.grinev.dto.ChatSessionDto
import ru.grinev.service.ChatService

@RestController
@RequestMapping("/api/v1/chat")
class ChatController(
    private val chatService: ChatService
) {

    @PostMapping("/sessions")
    fun sendMessageToNewChat(@RequestBody request: ChatRequest): ResponseEntity<ChatResponse> {
        val chatResponse = chatService.sendMessageToNewChat(request.message)
        return ResponseEntity.ok(chatResponse)
    }

    @PostMapping("/sessions/{sessionId}")
    fun sendMessage(@PathVariable sessionId: String, @RequestBody request: ChatRequest): ResponseEntity<ChatResponse> {
        val chatResponse = chatService.sendMessage(sessionId, request.message)
        return ResponseEntity.ok(chatResponse)
    }

    @GetMapping("/sessions")
    fun getSessions(): ResponseEntity<List<ChatSessionDto>> {
        val sessions = chatService.getSessions().map {
            ChatSessionDto(
                sessionId = it.sessionId,
                name = it.name,
                createdAt = it.createdAt
            )
        }
        return ResponseEntity.ok(sessions)
    }

    @GetMapping("/sessions/{sessionId}/messages")
    fun getSessionMessages(@PathVariable sessionId: String): ResponseEntity<ChatHistoryResponse> {
        val history = chatService.getChatHistory(sessionId).map {
            ChatMessageDto(
                role = it.messageType.name,
                content = it.text
            )
        }
        return ResponseEntity.ok(ChatHistoryResponse(sessionId, history))
    }

    @DeleteMapping("/sessions/{sessionId}")
    fun deleteSession(@PathVariable sessionId: String): ResponseEntity<Void> {
        chatService.deleteSession(sessionId)
        return ResponseEntity.noContent().build()
    }
}
