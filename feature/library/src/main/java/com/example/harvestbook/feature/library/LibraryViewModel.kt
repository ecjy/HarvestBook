package com.example.harvestbook.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.harvestbook.core.domain.usecase.AddBook
import com.example.harvestbook.core.domain.usecase.GetLibrary
import com.example.harvestbook.core.domain.usecase.LibraryEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class LibraryViewModel(
    getLibrary: GetLibrary,
    private val addBookUseCase: AddBook,
) : ViewModel() {
    val entries: Flow<List<LibraryEntry>> = getLibrary()

    fun addBook(title: String, author: String?, coverUrl: String?, onDone: (Long) -> Unit) {
        viewModelScope.launch {
            val id = addBookUseCase(title, author, coverUrl)
            onDone(id)
        }
    }
}
