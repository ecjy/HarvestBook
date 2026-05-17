package com.example.harvestbook.core.database.repository

import com.example.harvestbook.core.database.dao.AppStateDao
import com.example.harvestbook.core.database.entity.AppStateEntity
import com.example.harvestbook.core.domain.repository.AppStateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomAppStateRepository(private val dao: AppStateDao) : AppStateRepository {
    override fun observeLastBookId(packageName: String): Flow<Long?> =
        dao.observe(packageName).map { it?.lastBookId }

    override suspend fun getLastBookId(packageName: String): Long? =
        dao.getOnce(packageName)?.lastBookId

    override suspend fun setLastBookId(packageName: String, bookId: Long?, nowMs: Long) {
        dao.upsert(AppStateEntity(packageName = packageName, lastBookId = bookId, updatedAt = nowMs))
    }
}
