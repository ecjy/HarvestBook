package com.example.harvestbook.ui.manual

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.repository.AppStateRepository
import com.example.harvestbook.core.domain.repository.BookRepository
import com.example.harvestbook.core.domain.time.Clock
import com.example.harvestbook.core.domain.usecase.AddBook
import com.example.harvestbook.core.domain.usecase.SaveManualSession
import com.example.harvestbook.prefs.ActiveSession
import com.example.harvestbook.prefs.ActiveSessionPrefs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class StartSheetState(
    val books: List<Book> = emptyList(),
    val defaultBookId: Long? = null,
    val selectedBookId: Long? = null,
)

class ManualSessionViewModel(
    private val books: BookRepository,
    private val appState: AppStateRepository,
    private val activePrefs: ActiveSessionPrefs,
    private val addBookUseCase: AddBook,
    private val saveManualSession: SaveManualSession,
    private val clock: Clock,
) : ViewModel() {

    val active: Flow<ActiveSession?> = activePrefs.observe()

    private val _startState = MutableStateFlow(StartSheetState())
    val startState: StateFlow<StartSheetState> = _startState.asStateFlow()

    fun openStartSheet() {
        viewModelScope.launch {
            val all = books.observeAll().first()
            val last = appState.getLastBookId(ReadingSession.PACKAGE_HARDCOPY)
            val selected = last ?: all.firstOrNull()?.id
            _startState.value = StartSheetState(
                books = all,
                defaultBookId = last,
                selectedBookId = selected,
            )
        }
    }

    fun selectBook(bookId: Long) {
        _startState.value = _startState.value.copy(selectedBookId = bookId)
    }

    fun addBookInline(title: String, author: String?, coverUrl: String?) {
        viewModelScope.launch {
            val id = addBookUseCase(title, author, coverUrl)
            val newList = books.observeAll().first()
            _startState.value = _startState.value.copy(books = newList, selectedBookId = id)
        }
    }

    fun startTimer(onStarted: () -> Unit) {
        val bookId = _startState.value.selectedBookId ?: return
        viewModelScope.launch {
            activePrefs.start(bookId, clock.nowMs())
            onStarted()
        }
    }

    fun cancelActive() {
        viewModelScope.launch { activePrefs.clear() }
    }

    fun stopTimer(active: ActiveSession, photoUri: String?, notes: String?, onDone: () -> Unit) {
        viewModelScope.launch {
            val end = clock.nowMs()
            saveManualSession(
                bookId = active.bookId,
                startEpochMs = active.startEpochMs,
                endEpochMs = end,
                photoUri = photoUri,
                notes = notes,
            )
            activePrefs.clear()
            onDone()
        }
    }

    suspend fun bookById(id: Long): Book? = books.getById(id)
}
