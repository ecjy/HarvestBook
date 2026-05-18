package com.example.harvestbook.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.repository.BookRepository
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import com.example.harvestbook.core.domain.usecase.MarkIntentToRead
import com.example.harvestbook.core.domain.usecase.SetBookDefaultApp
import com.example.harvestbook.core.domain.usecase.UpdateSessionNotes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BookDetailViewModel(
    private val books: BookRepository,
    sessions: ReadingSessionRepository,
    private val setDefaultApp: SetBookDefaultApp,
    private val updateNotes: UpdateSessionNotes,
    private val markIntent: MarkIntentToRead,
    val bookId: Long,
) : ViewModel() {
    private val _book = MutableStateFlow<Book?>(null)
    val book: Flow<Book?> = _book.asStateFlow()

    val sessionsFlow: Flow<List<ReadingSession>> = sessions.observeForBook(bookId)

    init {
        viewModelScope.launch { _book.value = books.getById(bookId) }
    }

    fun setDefault(packageName: String?) {
        viewModelScope.launch {
            setDefaultApp(bookId, packageName)
            _book.value = books.getById(bookId)
        }
    }

    fun saveNotes(sessionId: Long, notes: String?) {
        viewModelScope.launch { updateNotes(sessionId, notes) }
    }

    /** Called when user taps "Open in [App]". Pre-assigns this book for the
     *  next detected reading session in that app. */
    fun markReading(packageName: String) {
        viewModelScope.launch { markIntent(packageName, bookId) }
    }
}
