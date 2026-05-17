package com.example.harvestbook.ui.attribution

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.repository.AppStateRepository
import com.example.harvestbook.core.domain.repository.BookRepository
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import com.example.harvestbook.core.domain.usecase.AddBook
import com.example.harvestbook.core.domain.usecase.AttributeSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class AttributionState(
    val session: ReadingSession? = null,
    val books: List<Book> = emptyList(),
    val defaultBookId: Long? = null,
    val selectedBookId: Long? = null,
    val notes: String = "",
)

class AttributionViewModel(
    private val sessions: ReadingSessionRepository,
    private val books: BookRepository,
    private val appState: AppStateRepository,
    private val attribute: AttributeSession,
    private val addBookUseCase: AddBook,
    val sessionId: Long,
) : ViewModel() {

    private val _state = MutableStateFlow(AttributionState())
    val state: StateFlow<AttributionState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val s = sessions.getById(sessionId)
            val allBooks = books.observeAll().first()
            val lastBookId = s?.let { appState.getLastBookId(it.packageName) }
            _state.value = AttributionState(
                session = s,
                books = allBooks,
                defaultBookId = lastBookId,
                selectedBookId = lastBookId,
            )
        }
    }

    fun select(bookId: Long?) {
        _state.value = _state.value.copy(selectedBookId = bookId)
    }

    fun updateNotes(text: String) {
        _state.value = _state.value.copy(notes = text)
    }

    fun addBookInline(title: String, author: String?, coverUrl: String?) {
        viewModelScope.launch {
            val id = addBookUseCase(title, author, coverUrl)
            val newList = books.observeAll().first()
            _state.value = _state.value.copy(books = newList, selectedBookId = id)
        }
    }

    fun confirm(onDone: () -> Unit) {
        viewModelScope.launch {
            attribute(sessionId, _state.value.selectedBookId, _state.value.notes)
            onDone()
        }
    }

    fun skip(onDone: () -> Unit) {
        viewModelScope.launch {
            attribute(sessionId, null, _state.value.notes)
            onDone()
        }
    }
}
