package com.example.harvestbook.feature.library

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.rememberAsyncImagePainter
import com.example.harvestbook.core.domain.search.BookSearchClient
import com.example.harvestbook.core.domain.search.BookSearchResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Search-based add-book dialog. Queries Google Books then OpenLibrary as fallback
 * via the provided [searchClient]. No manual entry — every book must come from search.
 *
 * onAdd is called with (title, author, coverUrl) so the caller persists via AddBook.
 */
@Composable
fun AddBookDialog(
    searchClient: BookSearchClient,
    onAdd: (title: String, author: String?, coverUrl: String?) -> Unit,
    onCancel: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<BookSearchResult>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var searched by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var debounceJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(query) {
        debounceJob?.cancel()
        if (query.length < 2) {
            results = emptyList()
            loading = false
            searched = false
            return@LaunchedEffect
        }
        loading = true
        debounceJob = scope.launch {
            delay(180)
            try {
                results = searchClient.search(query)
            } finally {
                loading = false
                searched = true
            }
        }
    }

    Dialog(onDismissRequest = onCancel) {
        Card(Modifier.padding(8.dp)) {
            Column(Modifier.padding(20.dp)) {
                Text("Add a book", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search title or author") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                if (loading) {
                    androidx.compose.material3.LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Box(modifier = Modifier.heightIn(min = 80.dp, max = 360.dp).fillMaxWidth()) {
                    when {
                        results.isEmpty() && searched && !loading -> Text(
                            "No results. Try a different query.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        results.isEmpty() && !searched -> Text(
                            "Type at least 2 letters.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            items(results, key = { "${it.title}|${it.author}|${it.coverUrl}" }) { r ->
                                Card(
                                    onClick = { onAdd(r.title, r.author, r.coverUrl) },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (r.coverUrl != null) {
                                            Image(
                                                painter = rememberAsyncImagePainter(r.coverUrl),
                                                contentDescription = null,
                                                modifier = Modifier.size(width = 36.dp, height = 52.dp),
                                            )
                                        } else {
                                            Box(Modifier.size(width = 36.dp, height = 52.dp))
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                r.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            r.author?.let {
                                                Text(
                                                    it,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onCancel) { Text("Cancel") }
                }
            }
        }
    }
}
