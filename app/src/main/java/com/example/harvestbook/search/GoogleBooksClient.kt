package com.example.harvestbook.search

import com.example.harvestbook.core.domain.search.BookSearchClient
import com.example.harvestbook.core.domain.search.BookSearchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class GoogleBooksClient : BookSearchClient {
    override suspend fun search(query: String, limit: Int): List<BookSearchResult> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        val q = URLEncoder.encode(query, "UTF-8")
        val url = URL("https://www.googleapis.com/books/v1/volumes?q=$q&maxResults=$limit&printType=books")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 5_000
            readTimeout = 5_000
            requestMethod = "GET"
        }
        try {
            if (conn.responseCode !in 200..299) return@withContext emptyList()
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val items = json.optJSONArray("items") ?: return@withContext emptyList()
            buildList {
                for (i in 0 until items.length()) {
                    val info = items.getJSONObject(i).optJSONObject("volumeInfo") ?: continue
                    val title = info.optString("title").ifBlank { continue }
                    val authors = info.optJSONArray("authors")
                    val author = if (authors != null && authors.length() > 0) {
                        (0 until authors.length()).joinToString(", ") { authors.getString(it) }
                    } else null
                    val cover = info.optJSONObject("imageLinks")?.let { links ->
                        (links.optString("thumbnail").takeIf { it.isNotBlank() }
                            ?: links.optString("smallThumbnail").takeIf { it.isNotBlank() })
                            ?.replace("http://", "https://")
                    }
                    add(BookSearchResult(title = title, author = author, coverUrl = cover, source = "google"))
                }
            }
        } finally {
            conn.disconnect()
        }
    }
}
