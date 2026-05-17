package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.repository.BookRepository

class SetBookDefaultApp(
    private val books: BookRepository,
) {
    suspend operator fun invoke(bookId: Long, packageName: String?) {
        val book = books.getById(bookId) ?: return
        books.upsert(book.copy(defaultPackageName = packageName))
    }
}
