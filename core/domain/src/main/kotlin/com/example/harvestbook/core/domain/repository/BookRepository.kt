package com.example.harvestbook.core.domain.repository

import com.example.harvestbook.core.domain.model.Book
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun observeAll(): Flow<List<Book>>
    suspend fun getById(id: Long): Book?
    suspend fun upsert(book: Book): Long
    suspend fun delete(book: Book)
}
