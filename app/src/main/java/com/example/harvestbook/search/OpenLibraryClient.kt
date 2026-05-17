package com.example.harvestbook.search

import com.example.harvestbook.core.domain.search.BookSearchClient
import com.example.harvestbook.core.domain.search.BookSearchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class OpenLibraryClient : BookSearchClient {
    override suspend fun search(query: String, limit: Int): List<BookSearchResult> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        val q = URLEncoder.encode(query, "UTF-8")
        val url = URL("https://openlibrary.org/search.json?q=$q&limit=$limit&fields=title,author_name,cover_i")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 5_000
            readTimeout = 5_000
            requestMethod = "GET"
        }
        try {
            if (conn.responseCode !in 200..299) return@withContext emptyList()
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val docs = json.optJSONArray("docs") ?: return@withContext emptyList()
            buildList {
                for (i in 0 until docs.length()) {
                    val doc = docs.getJSONObject(i)
                    val title = doc.optString("title").ifBlank { continue }
                    val authors = doc.optJSONArray("author_name")
                    val author = if (authors != null && authors.length() > 0) {
                        (0 until authors.length()).joinToString(", ") { authors.getString(it) }
                    } else null
                    val coverId = doc.optInt("cover_i", -1).takeIf { it > 0 }
                    val cover = coverId?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" }
                    add(BookSearchResult(title = title, author = author, coverUrl = cover, source = "openlibrary"))
                }
            }
        } finally {
            conn.disconnect()
        }
    }
}
