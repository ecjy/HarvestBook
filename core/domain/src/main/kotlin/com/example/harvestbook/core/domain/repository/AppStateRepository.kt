package com.example.harvestbook.core.domain.repository

import kotlinx.coroutines.flow.Flow

interface AppStateRepository {
    fun observeLastBookId(packageName: String): Flow<Long?>
    suspend fun getLastBookId(packageName: String): Long?
    suspend fun setLastBookId(packageName: String, bookId: Long?, nowMs: Long)
}
