package com.example.harvestbook.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.harvestbook.core.database.entity.AppStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppStateDao {

    @Query("SELECT * FROM app_state WHERE packageName = :packageName")
    fun observe(packageName: String): Flow<AppStateEntity?>

    @Query("SELECT * FROM app_state WHERE packageName = :packageName")
    suspend fun getOnce(packageName: String): AppStateEntity?

    @Upsert
    suspend fun upsert(state: AppStateEntity)
}
