package com.example.harvestbook.core.domain.model

data class TrackedApp(
    val packageName: String,
    val displayName: String,
    val enabled: Boolean,
)
