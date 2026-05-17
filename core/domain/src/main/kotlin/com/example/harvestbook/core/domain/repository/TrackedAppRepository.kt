package com.example.harvestbook.core.domain.repository

import com.example.harvestbook.core.domain.model.TrackedApp
import kotlinx.coroutines.flow.Flow

interface TrackedAppRepository {
    fun observeAll(): Flow<List<TrackedApp>>
    fun observeEnabled(): Flow<List<TrackedApp>>
    suspend fun upsert(app: TrackedApp)
    suspend fun setEnabled(packageName: String, enabled: Boolean)
}
