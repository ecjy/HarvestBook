package com.example.harvestbook.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.harvestbook.core.database.dao.AppStateDao
import com.example.harvestbook.core.database.dao.BookDao
import com.example.harvestbook.core.database.dao.ReadingSessionDao
import com.example.harvestbook.core.database.dao.TrackedAppDao
import com.example.harvestbook.core.database.entity.AppStateEntity
import com.example.harvestbook.core.database.entity.BookEntity
import com.example.harvestbook.core.database.entity.ReadingSessionEntity
import com.example.harvestbook.core.database.entity.TrackedAppEntity

@Database(
    entities = [
        BookEntity::class,
        ReadingSessionEntity::class,
        TrackedAppEntity::class,
        AppStateEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class HarvestBookDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun readingSessionDao(): ReadingSessionDao
    abstract fun trackedAppDao(): TrackedAppDao
    abstract fun appStateDao(): AppStateDao
}
