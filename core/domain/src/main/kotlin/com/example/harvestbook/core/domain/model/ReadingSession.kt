package com.example.harvestbook.core.domain.model

enum class SessionSource { AUTO, MANUAL }

data class ReadingSession(
    val id: Long,
    val bookId: Long?,
    val packageName: String,
    val startEpochMs: Long,
    val endEpochMs: Long,
    val confirmed: Boolean,
    val source: SessionSource = SessionSource.AUTO,
    val photoUri: String? = null,
    val notes: String? = null,
) {
    val durationMs: Long get() = endEpochMs - startEpochMs

    companion object {
        const val PACKAGE_HARDCOPY = "harvestbook.hardcopy"
    }
}
