package ru.grinev.controller

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import ru.grinev.dto.ErrorResponse
import ru.grinev.service.exception.SessionNotFoundException

@RestControllerAdvice
class ChatExceptionHandler {

    @ExceptionHandler(SessionNotFoundException::class)
    fun handleSessionNotFound(exception: SessionNotFoundException): ResponseEntity<ErrorResponse> {
        val body = ErrorResponse(
            code = "SESSION_NOT_FOUND",
            message = exception.message ?: "Session not found"
        )
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body)
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneralError(exception: Exception): ResponseEntity<ErrorResponse> {
        val body = ErrorResponse(
            code = "INTERNAL_ERROR",
            message = exception.message ?: "Internal server error"
        )
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body)
    }
}
