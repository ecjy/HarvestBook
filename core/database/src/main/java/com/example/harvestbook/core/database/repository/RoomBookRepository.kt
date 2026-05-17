package com.example.harvestbook.core.database.repository

import com.example.harvestbook.core.database.dao.BookDao
import com.example.harvestbook.core.database.mapper.toDomain
import com.example.harvestbook.core.database.mapper.toEntity
import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomBookRepository(private val dao: BookDao) : BookRepository {
    override fun observeAll(): Flow<List<Book>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Long): Book? = dao.getById(id)?.toDomain()

    override suspend fun upsert(book: Book): Long = dao.upsert(book.toEntity())

    override suspend fun delete(book: Book) = dao.delete(book.toEntity())
}
