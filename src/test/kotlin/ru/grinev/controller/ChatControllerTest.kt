package ru.grinev.controller

import org.hamcrest.Matchers.equalTo
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.mockito.BDDMockito.willDoNothing
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import ru.grinev.model.ChatSession
import ru.grinev.service.ChatService
import ru.grinev.service.exception.SessionNotFoundException
import java.time.Instant
import org.springframework.ai.chat.messages.UserMessage
import org.springframework.ai.chat.messages.AssistantMessage

@WebMvcTest(controllers = [ChatController::class])
@Import(ChatExceptionHandler::class)
class ChatControllerTest @Autowired constructor(
    private val mockMvc: MockMvc
) {

    @MockBean
    private lateinit var chatService: ChatService

    @Test
    fun `should return list of sessions`() {
        val sessions = listOf(
            ChatSession("session-1", "Welcome session", Instant.parse("2025-09-28T10:00:00Z"))
        )
        given(chatService.getSessions()).willReturn(sessions)

        mockMvc.perform(get("/api/v1/chat/sessions"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].sessionId").value("session-1"))
            .andExpect(jsonPath("$[0].name").value("Welcome session"))
            .andExpect(jsonPath("$[0].createdAt").value("2025-09-28T10:00:00Z"))
    }

    @Test
    fun `should return chat history for session`() {
        val messages = listOf(
            UserMessage("Hello"),
            AssistantMessage("Hello! How can I help you?")
        )
        given(chatService.getChatHistory("session-1")).willReturn(messages)

        mockMvc.perform(get("/api/v1/chat/sessions/session-1/messages"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.sessionId").value("session-1"))
            .andExpect(jsonPath("$.history[0].role").value("USER"))
            .andExpect(jsonPath("$.history[0].content").value("Hello"))
            .andExpect(jsonPath("$.history[1].role").value("ASSISTANT"))
            .andExpect(jsonPath("$.history[1].content").value("Hello! How can I help you?"))
    }

    @Test
    fun `should delete session`() {
        willDoNothing().given(chatService).deleteSession("session-1")

        mockMvc.perform(delete("/api/v1/chat/sessions/session-1"))
            .andExpect(status().isNoContent)
    }

    @Test
    fun `should return 404 when session not found`() {
        given(chatService.getChatHistory("unknown")).willThrow(SessionNotFoundException("unknown"))

        mockMvc.perform(get("/api/v1/chat/sessions/unknown/messages"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.code", equalTo("SESSION_NOT_FOUND")))
            .andExpect(jsonPath("$.message").value("Session with ID unknown was not found"))
    }
}
