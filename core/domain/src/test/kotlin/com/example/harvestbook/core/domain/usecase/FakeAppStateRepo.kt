package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.repository.AppStateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeAppStateRepo : AppStateRepository {
    private data class Row(val pkg: String, val bookId: Long?, val updatedAt: Long)
    private val state = MutableStateFlow<List<Row>>(emptyList())

    override fun observeLastBookId(packageName: String): Flow<Long?> =
        state.map { rows -> rows.firstOrNull { it.pkg == packageName }?.bookId }

    override suspend fun getLastBookId(packageName: String): Long? =
        state.value.firstOrNull { it.pkg == packageName }?.bookId

    override suspend fun setLastBookId(packageName: String, bookId: Long?, nowMs: Long) {
        state.value = state.value.filterNot { it.pkg == packageName } +
            Row(packageName, bookId, nowMs)
    }
}
