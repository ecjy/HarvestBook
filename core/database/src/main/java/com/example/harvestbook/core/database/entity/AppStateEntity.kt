package com.example.harvestbook.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "app_state",
    foreignKeys = [
        ForeignKey(
            entity = TrackedAppEntity::class,
            parentColumns = ["packageName"],
            childColumns = ["packageName"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["lastBookId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("lastBookId")]
)
data class AppStateEntity(
    @PrimaryKey val packageName: String,
    val lastBookId: Long?,
    val updatedAt: Long
)
