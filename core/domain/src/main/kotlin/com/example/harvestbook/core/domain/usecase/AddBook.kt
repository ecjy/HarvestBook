package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.repository.BookRepository
import com.example.harvestbook.core.domain.time.Clock

class AddBook(
    private val books: BookRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(title: String, author: String?, coverUrl: String? = null): Long {
        return books.upsert(
            Book(
                id = 0,
                title = title.trim(),
                author = author?.trim()?.ifBlank { null },
                createdAt = clock.nowMs(),
                coverUrl = coverUrl?.trim()?.ifBlank { null },
            )
        )
    }
}
