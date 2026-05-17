package com.example.harvestbook.core.domain.model

data class ReadingSession(
    val id: Long,
    val bookId: Long?,
    val packageName: String,
    val startEpochMs: Long,
    val endEpochMs: Long,
    val confirmed: Boolean,
) {
    val durationMs: Long get() = endEpochMs - startEpochMs
}
