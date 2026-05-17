package com.example.harvestbook.feature.library

import androidx.lifecycle.ViewModel
import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.repository.BookRepository
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class BookDetailViewModel(
    private val books: BookRepository,
    sessions: ReadingSessionRepository,
    val bookId: Long,
) : ViewModel() {
    val book: Flow<Book?> = flow { emit(books.getById(bookId)) }
    val sessionsFlow: Flow<List<ReadingSession>> = sessions.observeForBook(bookId)
}
