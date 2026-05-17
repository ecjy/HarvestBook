package com.example.harvestbook.core.domain.model

data class Book(
    val id: Long,
    val title: String,
    val author: String?,
    val createdAt: Long,
    val coverUrl: String? = null,
    val defaultPackageName: String? = null,
)
