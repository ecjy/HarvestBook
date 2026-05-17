package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.repository.ReadingSessionRepository

class UpdateSessionNotes(
    private val sessions: ReadingSessionRepository,
) {
    suspend operator fun invoke(sessionId: Long, notes: String?) {
        val s = sessions.getById(sessionId) ?: return
        sessions.update(s.copy(notes = notes?.trim()?.ifBlank { null }))
    }
}
