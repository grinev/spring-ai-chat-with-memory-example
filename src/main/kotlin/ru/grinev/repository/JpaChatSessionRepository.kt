package ru.grinev.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import ru.grinev.model.ChatSession

@Repository
interface JpaChatSessionRepository : JpaRepository<ChatSession, String>