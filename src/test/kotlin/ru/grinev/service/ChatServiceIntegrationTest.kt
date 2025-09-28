package ru.grinev.service

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.slf4j.LoggerFactory
import org.springframework.ai.chat.messages.MessageType
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.net.HttpURLConnection
import java.net.URL

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ChatServiceIntegrationTest {

    @Autowired
    private lateinit var chatService: ChatService

    private val baseUrl: String by lazy { ollamaBaseUrl() }

    private val logger = LoggerFactory.getLogger(ChatServiceIntegrationTest::class.java)

    @Test
    fun `should call real ollama and keep conversation history`() {
        assumeTrue(isServiceAvailable()) { "Ollama is not available at $baseUrl" }

        val firstResponse = chatService.sendMessageToNewChat("Hi, Ollama! Tell me the number 7.")
        logger.info("First Ollama response: {}", firstResponse.message)
        assertThat(firstResponse.message).isNotBlank()

        val conversationId = firstResponse.sessionId

        val secondResponse = chatService.sendMessage(conversationId, "Thanks! Remind me which number you mentioned?")
        logger.info("Second Ollama response: {}", secondResponse.message)
        assertThat(secondResponse.message).isNotBlank()

        val history = chatService.getChatHistory(conversationId)
        logger.info("Chat history ({} messages): {}", history.size, history)

        assertThat(history).hasSizeGreaterThanOrEqualTo(4)
        val userMessagesCount = history.count { it.messageType == MessageType.USER }
        val assistantMessagesCount = history.count { it.messageType == MessageType.ASSISTANT }

        assertThat(userMessagesCount).isGreaterThanOrEqualTo(2)
        assertThat(assistantMessagesCount).isGreaterThanOrEqualTo(2)
    }

    private fun isServiceAvailable(): Boolean {
        return try {
            val url = URL("$baseUrl/api/tags")
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 1_000
            connection.readTimeout = 1_000
            connection.requestMethod = "GET"
            connection.responseCode in 200..299
        } catch (ex: Exception) {
            logger.warn("Failed to connect to Ollama at {}: {}", baseUrl, ex.message)
            false
        }
    }

    private fun ollamaBaseUrl(): String {
        val property = System.getProperty("spring.ai.ollama.base-url")
        if (!property.isNullOrBlank()) {
            return property
        }
        val env = System.getenv("SPRING_AI_OLLAMA_BASE_URL")
        if (!env.isNullOrBlank()) {
            return env
        }
        return "http://localhost:11434"
    }
}
