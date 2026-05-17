package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeBookRepo : BookRepository {
    private val state = MutableStateFlow<List<Book>>(emptyList())
    private var nextId = 1L

    fun put(b: Book) {
        val withId = if (b.id == 0L) b.copy(id = nextId++) else b
        state.value = state.value.filterNot { it.id == withId.id } + withId
    }

    override fun observeAll(): Flow<List<Book>> = state
    override suspend fun getById(id: Long): Book? = state.value.firstOrNull { it.id == id }
    override suspend fun upsert(book: Book): Long {
        val withId = if (book.id == 0L) book.copy(id = nextId++) else book
        state.value = state.value.filterNot { it.id == withId.id } + withId
        return withId.id
    }
    override suspend fun delete(book: Book) {
        state.value = state.value.filterNot { it.id == book.id }
    }
}
