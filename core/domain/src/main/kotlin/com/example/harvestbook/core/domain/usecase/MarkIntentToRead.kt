package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.repository.AppStateRepository
import com.example.harvestbook.core.domain.time.Clock

/**
 * Records that the user is about to read [bookId] in app [packageName].
 * Stores it as the "last book" for that app so the next detected session
 * auto-pre-assigns to it. The attribution prompt still surfaces so the user
 * can confirm or switch if they actually opened a different book.
 */
class MarkIntentToRead(
    private val appState: AppStateRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(packageName: String, bookId: Long) {
        appState.setLastBookId(packageName, bookId, clock.nowMs())
    }
}
