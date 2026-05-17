package com.example.harvestbook.core.domain.search

data class BookSearchResult(
    val title: String,
    val author: String?,
    val coverUrl: String?,
    val source: String,
)

interface BookSearchClient {
    suspend fun search(query: String, limit: Int = 15): List<BookSearchResult>
}

class CompositeBookSearch(
    private val primary: BookSearchClient,
    private val fallback: BookSearchClient,
) : BookSearchClient {
    override suspend fun search(query: String, limit: Int): List<BookSearchResult> {
        val first = runCatching { primary.search(query, limit) }.getOrDefault(emptyList())
        if (first.isNotEmpty()) return first
        return runCatching { fallback.search(query, limit) }.getOrDefault(emptyList())
    }
}
