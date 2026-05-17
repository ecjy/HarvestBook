package com.example.harvestbook.core.database.repository

import com.example.harvestbook.core.database.dao.TrackedAppDao
import com.example.harvestbook.core.database.mapper.toDomain
import com.example.harvestbook.core.database.mapper.toEntity
import com.example.harvestbook.core.domain.model.TrackedApp
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomTrackedAppRepository(private val dao: TrackedAppDao) : TrackedAppRepository {
    override fun observeAll(): Flow<List<TrackedApp>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeEnabled(): Flow<List<TrackedApp>> =
        dao.observeEnabled().map { list -> list.map { it.toDomain() } }

    override suspend fun upsert(app: TrackedApp) = dao.upsert(app.toEntity())

    override suspend fun setEnabled(packageName: String, enabled: Boolean) =
        dao.setEnabled(packageName, enabled)
}
