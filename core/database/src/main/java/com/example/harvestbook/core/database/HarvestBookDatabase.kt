package com.example.harvestbook.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 5,
    exportSchema = true,
)
abstract class HarvestBookDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun readingSessionDao(): ReadingSessionDao
    abstract fun trackedAppDao(): TrackedAppDao
    abstract fun appStateDao(): AppStateDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE reading_sessions ADD COLUMN source TEXT NOT NULL DEFAULT 'auto'")
                db.execSQL("ALTER TABLE reading_sessions ADD COLUMN photoUri TEXT")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE books ADD COLUMN coverUrl TEXT")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE books ADD COLUMN defaultPackageName TEXT")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE reading_sessions ADD COLUMN notes TEXT")
            }
        }
    }
}
