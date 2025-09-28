package ru.grinev.service.exception

class SessionNotFoundException(
    val sessionId: String
) : RuntimeException("Session with ID $sessionId was not found")
