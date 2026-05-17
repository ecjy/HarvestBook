package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.repository.AppStateRepository
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import com.example.harvestbook.core.domain.time.Clock

class AttributeSession(
    private val sessions: ReadingSessionRepository,
    private val appState: AppStateRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(sessionId: Long, bookId: Long?) {
        val s = sessions.getById(sessionId) ?: return
        sessions.update(s.copy(bookId = bookId, confirmed = true))
        if (bookId != null) {
            appState.setLastBookId(s.packageName, bookId, clock.nowMs())
        }
    }
}
