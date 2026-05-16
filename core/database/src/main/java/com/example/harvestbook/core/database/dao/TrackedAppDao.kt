package com.example.harvestbook.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.harvestbook.core.database.entity.TrackedAppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackedAppDao {

    @Query("SELECT * FROM tracked_apps ORDER BY displayName")
    fun observeAll(): Flow<List<TrackedAppEntity>>

    @Query("SELECT * FROM tracked_apps WHERE enabled = 1 ORDER BY displayName")
    fun observeEnabled(): Flow<List<TrackedAppEntity>>

    @Upsert
    suspend fun upsert(app: TrackedAppEntity)

    @Query("UPDATE tracked_apps SET enabled = :enabled WHERE packageName = :packageName")
    suspend fun setEnabled(packageName: String, enabled: Boolean)
}
