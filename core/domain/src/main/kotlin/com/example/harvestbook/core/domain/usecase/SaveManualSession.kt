package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.model.SessionSource
import com.example.harvestbook.core.domain.repository.AppStateRepository
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import com.example.harvestbook.core.domain.time.Clock

class SaveManualSession(
    private val sessions: ReadingSessionRepository,
    private val appState: AppStateRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(
        bookId: Long,
        startEpochMs: Long,
        endEpochMs: Long,
        photoUri: String?,
        notes: String? = null,
    ): Long {
        require(endEpochMs > startEpochMs) { "endEpochMs must be after startEpochMs" }
        val id = sessions.insert(
            ReadingSession(
                id = 0L,
                bookId = bookId,
                packageName = ReadingSession.PACKAGE_HARDCOPY,
                startEpochMs = startEpochMs,
                endEpochMs = endEpochMs,
                confirmed = true,
                source = SessionSource.MANUAL,
                photoUri = photoUri,
                notes = notes?.trim()?.ifBlank { null },
            )
        )
        appState.setLastBookId(ReadingSession.PACKAGE_HARDCOPY, bookId, clock.nowMs())
        return id
    }
}
