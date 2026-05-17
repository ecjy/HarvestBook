package com.example.harvestbook.core.database.mapper

import com.example.harvestbook.core.database.entity.BookEntity
import com.example.harvestbook.core.database.entity.ReadingSessionEntity
import com.example.harvestbook.core.database.entity.TrackedAppEntity
import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.model.TrackedApp

fun BookEntity.toDomain() = Book(id, title, author, createdAt)
fun Book.toEntity() = BookEntity(id, title, author, createdAt)

fun ReadingSessionEntity.toDomain() = ReadingSession(
    id = id, bookId = bookId, packageName = packageName,
    startEpochMs = startEpochMs, endEpochMs = endEpochMs, confirmed = confirmed,
)

fun ReadingSession.toEntity() = ReadingSessionEntity(
    id = id, bookId = bookId, packageName = packageName,
    startEpochMs = startEpochMs, endEpochMs = endEpochMs, confirmed = confirmed,
)

fun TrackedAppEntity.toDomain() = TrackedApp(packageName, displayName, enabled)
fun TrackedApp.toEntity() = TrackedAppEntity(packageName, displayName, enabled)
