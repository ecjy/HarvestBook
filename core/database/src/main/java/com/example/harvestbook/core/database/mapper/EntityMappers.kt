package com.example.harvestbook.core.database.mapper

import com.example.harvestbook.core.database.entity.BookEntity
import com.example.harvestbook.core.database.entity.ReadingSessionEntity
import com.example.harvestbook.core.database.entity.TrackedAppEntity
import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.model.TrackedApp

fun BookEntity.toDomain() = Book(id, title, author, createdAt, coverUrl, defaultPackageName)
fun Book.toEntity() = BookEntity(id, title, author, createdAt, coverUrl, defaultPackageName)

fun ReadingSessionEntity.toDomain() = ReadingSession(
    id = id,
    bookId = bookId,
    packageName = packageName,
    startEpochMs = startEpochMs,
    endEpochMs = endEpochMs,
    confirmed = confirmed,
    source = if (source == ReadingSessionEntity.SOURCE_MANUAL)
        com.example.harvestbook.core.domain.model.SessionSource.MANUAL
    else com.example.harvestbook.core.domain.model.SessionSource.AUTO,
    photoUri = photoUri,
    notes = notes,
)

fun ReadingSession.toEntity() = ReadingSessionEntity(
    id = id,
    bookId = bookId,
    packageName = packageName,
    startEpochMs = startEpochMs,
    endEpochMs = endEpochMs,
    confirmed = confirmed,
    source = when (source) {
        com.example.harvestbook.core.domain.model.SessionSource.MANUAL -> ReadingSessionEntity.SOURCE_MANUAL
        com.example.harvestbook.core.domain.model.SessionSource.AUTO -> ReadingSessionEntity.SOURCE_AUTO
    },
    photoUri = photoUri,
    notes = notes,
)

fun TrackedAppEntity.toDomain() = TrackedApp(packageName, displayName, enabled)
fun TrackedApp.toEntity() = TrackedAppEntity(packageName, displayName, enabled)
