package com.example.harvestbook.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.harvestbook.core.domain.usecase.LibraryEntry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    searchClient: com.example.harvestbook.core.domain.search.BookSearchClient,
    onClickBook: (bookId: Long) -> Unit,
) {
    val entries by viewModel.entries.collectAsState(initial = emptyList())
    var showAdd by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val now = remember { System.currentTimeMillis() }
    val recencyCutoffMs = 7L * 24 * 60 * 60 * 1000

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Bookshelves", style = MaterialTheme.typography.headlineMedium)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdd = true },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) { Text("+", style = MaterialTheme.typography.headlineMedium) }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        val visible = entries.filter {
            query.isBlank() ||
                it.book.title.contains(query, ignoreCase = true) ||
                (it.book.author?.contains(query, ignoreCase = true) == true)
        }
        val (current, older) = visible.partition {
            it.lastReadEpochMs != null && now - it.lastReadEpochMs!! <= recencyCutoffMs
        }
        val maxTotal = visible.maxOfOrNull { it.totalMs }?.coerceAtLeast(1L) ?: 1L

        if (entries.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📚", style = MaterialTheme.typography.displayMedium)
                    Spacer(Modifier.height(12.dp))
                    Text("No books yet", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Tap + to search and add one,\nor attribute a reading session.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search books") },
                    singleLine = true,
                    leadingIcon = { Text("🔍") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                )
                Spacer(Modifier.height(12.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (current.isNotEmpty()) {
                        item("h-current") {
                            SectionLabel("CURRENTLY READING")
                            Spacer(Modifier.height(8.dp))
                        }
                        items(current, key = { it.book.id }) { entry ->
                            BookCard(entry, maxTotal, onClick = { onClickBook(entry.book.id) })
                        }
                    }
                    if (older.isNotEmpty()) {
                        item("h-older") {
                            Spacer(Modifier.height(8.dp))
                            SectionLabel("OLDER")
                            Spacer(Modifier.height(8.dp))
                        }
                        items(older, key = { it.book.id }) { entry ->
                            BookCard(entry, maxTotal, onClick = { onClickBook(entry.book.id) })
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddBookDialog(
            searchClient = searchClient,
            onAdd = { title, author, cover ->
                viewModel.addBook(title, author, cover) {
                    showAdd = false
                }
            },
            onCancel = { showAdd = false },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookCard(entry: LibraryEntry, maxTotal: Long, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BookCover(title = entry.book.title, coverUrl = entry.book.coverUrl, width = 48.dp, height = 64.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        entry.book.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        formatDuration(entry.totalMs),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                entry.book.author?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(8.dp))
                ProgressBar(fraction = (entry.totalMs.toFloat() / maxTotal.toFloat()).coerceIn(0f, 1f))
                Spacer(Modifier.height(6.dp))
                Text(
                    buildString {
                        append("${entry.sessionsCount} session${if (entry.sessionsCount != 1) "s" else ""}")
                        entry.lastReadEpochMs?.let { append(" · last ${relativeDay(it)}") }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ProgressBar(fraction: Float) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceAtLeast(0.04f))
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.primary),
        )
    }
}

private fun relativeDay(epochMs: Long): String {
    val nowMs = System.currentTimeMillis()
    val diffMs = nowMs - epochMs
    val days = diffMs / (1000L * 60 * 60 * 24)
    return when {
        days <= 0 -> "today"
        days == 1L -> "yesterday"
        days < 7 -> "$days days ago"
        days < 14 -> "1 week ago"
        days < 30 -> "${days / 7} weeks ago"
        days < 60 -> "1 month ago"
        days < 365 -> "${days / 30} months ago"
        else -> "${days / 365} years ago"
    }
}

private fun formatDuration(ms: Long): String {
    val totalMin = ms / 60_000
    val h = totalMin / 60
    val m = totalMin % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}
