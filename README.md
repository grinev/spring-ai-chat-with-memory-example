# Spring AI Chat with Memory

An opinionated Spring Boot starter that demonstrates how to build a local Retrieval-Augmented Generation (RAG) chat experience backed by [Spring AI](https://spring.io/projects/spring-ai) and [Ollama](https://ollama.com/). The project showcases how to manage conversation sessions, persist short-term memory, and serve a lightweight web UI for interactive chatting with local LLMs.

## Features
* __Chat sessions with memory__ — each conversation is tracked by `sessionId`, persisted via `ChatMemory` (in-memory or HSQLDB), and can be resumed at any time.
* __Ollama integration__ — the backend streams prompts to a locally hosted Ollama model (`qwen3:4b` by default) and returns responses to the UI.
* __Thymeleaf web client__ — a minimal responsive UI served from `templates/chat.html` with dynamic interaction handled by `static/js/chat.js`.
* __Clean Spring architecture__ — Kotlin-based controllers, services, repositories, and DTOs structured for clarity and easy extension.
* __Extensive tests__ — MVC unit tests for the REST API and an integration test that can hit a real Ollama instance when available.

## Tech Stack
* JVM: Kotlin 2.2, Spring Boot 3.5
* AI: Spring AI ChatClient, ChatMemory, Ollama chat starter
* Data storage: in-memory or HSQLDB repositories for sessions and message windows
* Frontend: Thymeleaf template, vanilla JavaScript, modern CSS
* Build: Gradle, JUnit 5, MockMvc

## Architecture Overview
* __`SpringAIChatWithMemoryExampleApplication.kt`__ — bootstraps the Spring context.
* __`config/ChatConfig.kt`__ — wires the `ChatClient` with a `MessageWindowChatMemory` and default advisors.
* __`service/ChatService.kt`__ — core orchestrator for creating sessions, calling the LLM, and fetching history.
* __`controller/ChatController.kt`__ — REST API exposing chat operations.
* __`controller/PageController.kt`__ — serves the web UI shell.
* __`repository/InMemoryChatSessionRepository.kt`__ — stores session metadata (IDs, names, timestamps) in memory.
* __`repository/DatabaseChatSessionRepository.kt`__ — stores session metadata in HSQLDB.
* __`templates/chat.html` & `static/js/chat.js`__ — render and drive the single-page chat experience.

## Project Structure
```text
src/
  main/
    kotlin/
      SpringAIChatWithMemoryExampleApplication.kt
      ru/grinev/
        config/ChatConfig.kt
        controller/
          ChatController.kt
          ChatExceptionHandler.kt
          PageController.kt
        dto/ChatMessages.kt
        model/ChatSession.kt
        repository/
          ChatSessionRepository.kt
          InMemoryChatSessionRepository.kt
          DatabaseChatSessionRepository.kt
          JpaChatSessionRepository.kt
        service/
          ChatService.kt
          exception/SessionNotFoundException.kt
    resources/
      application.yaml
      templates/chat.html
      static/
        css/chat.css
        js/chat.js
  test/
    kotlin/ru/grinev/
      controller/OllamaControllerTest.kt
      service/ChatServiceIntegrationTest.kt
```

## Getting Started
* __Prerequisites__
  * JDK 17+
  * Local [Ollama](https://ollama.com/download) installation
  * (Optional) Node.js/npm if you plan to extend the frontend build tooling

1. Clone the repository and enter the project directory.
2. Install and start Ollama, then download a model:
   ```bash
   ollama pull qwen3:4b
   ollama run qwen3:4b
   ```
3. Configure the backend (see [Configuration](#configuration)).
4. Launch the Spring Boot application:
   ```bash
   ./gradlew bootRun
   ```
5. Open `http://localhost:8080` in your browser to access the chat UI.

## Configuration
Application defaults live in `src/main/resources/application.yaml`:

```yaml
spring:
  application:
    name: spring-ai-chat-with-memory-example
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: qwen3:4b
```

Override settings via JVM properties or environment variables, for example:

* `SPRING_AI_OLLAMA_BASE_URL` — point to a remote Ollama host.
* `SPRING_AI_OLLAMA_CHAT_OPTIONS_MODEL` — change the default model name.
* `spring.jpa.hibernate.ddl-auto` — set to `update` to use HSQLDB persistence.

For production, consider externalizing configuration (e.g., Docker secrets, `.env` files, or Spring Config Server).

## API Reference
Base path: `/api/v1/chat`

* `POST /sessions` — start a new chat session. Body: `{ "message": "Hello" }`
* `POST /sessions/{sessionId}` — continue an existing session. Body: `{ "message": "..." }`
* `GET /sessions` — list sessions with IDs, names, and timestamps.
* `GET /sessions/{sessionId}/messages` — fetch chat history for a session.
* `DELETE /sessions/{sessionId}` — remove a session and clear its memory window.

Responses use `ChatResponse` and `ChatHistoryResponse` DTOs defined in `dto/ChatMessages.kt`.

## Running Tests
The project includes MVC and integration tests:

```bash
./gradlew test
```

`ChatServiceIntegrationTest` assumes an Ollama instance is reachable at the configured base URL. The test automatically skips when the service is unavailable.

## Other Projects
* [OpenCode Telegram Bot](https://github.com/grinev/opencode-telegram-bot) — Telegram bot client for OpenCode CLI: run and monitor AI coding tasks from your phone while everything runs locally on your machine.

## License
Distributed under the MIT License. See `LICENSE` for more information.

