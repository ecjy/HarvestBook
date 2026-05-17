package com.example.harvestbook.ui.attribution

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.harvestbook.core.domain.model.AppPresets
import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.model.BookCoverPalette
import com.example.harvestbook.feature.library.AddBookDialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttributionSheet(
    viewModel: AttributionViewModel,
    searchClient: com.example.harvestbook.core.domain.search.BookSearchClient,
    onDone: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDone, sheetState = sheetState) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
            Text("What did you read?", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(12.dp))

            state.session?.let { s ->
                SessionMetaCard(
                    appName = AppPresets.ALL.firstOrNull { it.packageName == s.packageName }?.displayName ?: s.packageName,
                    durationMs = s.endEpochMs - s.startEpochMs,
                    startMs = s.startEpochMs,
                    endMs = s.endEpochMs,
                )
                Spacer(Modifier.height(16.dp))
            }

            if (state.books.isEmpty()) {
                Text(
                    "Your bookshelf is empty. Add your first book:",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = { showAdd = true }) { Text("+ Add book") }
            } else {
                val defaultBook = state.defaultBookId?.let { id ->
                    state.books.firstOrNull { it.id == id }
                }
                val others = state.books.filter { it.id != state.defaultBookId }

                if (defaultBook != null) {
                    val appName = state.session?.packageName
                        ?.let { pkg -> AppPresets.ALL.firstOrNull { it.packageName == pkg }?.displayName }
                        ?: "this app"
                    SectionLabel("LAST BOOK IN ${appName.uppercase()}")
                    Spacer(Modifier.height(8.dp))
                    BookRadioRow(
                        book = defaultBook,
                        selected = state.selectedBookId == defaultBook.id,
                        highlighted = true,
                        onClick = { viewModel.select(defaultBook.id) },
                    )
                    Spacer(Modifier.height(16.dp))
                }

                if (others.isNotEmpty()) {
                    SectionLabel("YOUR BOOKSHELF")
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(others, key = { it.id }) { book ->
                            BookRadioRow(
                                book = book,
                                selected = state.selectedBookId == book.id,
                                highlighted = false,
                                onClick = { viewModel.select(book.id) },
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                AddBookTile(onClick = { showAdd = true })
            }

            Spacer(Modifier.height(20.dp))
            SectionLabel("NOTES (OPTIONAL)")
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = state.notes,
                onValueChange = { viewModel.updateNotes(it) },
                placeholder = { Text("Highlights, thoughts, page you stopped on…") },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
            )

            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = { viewModel.skip(onDone) }) { Text("Wasn't reading") }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = { viewModel.confirm(onDone) },
                    enabled = state.selectedBookId != null,
                    shape = RoundedCornerShape(24.dp),
                ) { Text("Confirm") }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
    if (showAdd) {
        AddBookDialog(
            searchClient = searchClient,
            onAdd = { title, author, cover ->
                viewModel.addBookInline(title, author, cover)
                showAdd = false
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

@Composable
private fun SessionMetaCard(appName: String, durationMs: Long, startMs: Long, endMs: Long) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppLetterTile(appName)
            Spacer(Modifier.width(12.dp))
            Column {
                val mins = durationMs / 60_000
                Text(
                    "$appName  ·  $mins min",
                    style = MaterialTheme.typography.titleSmall,
                )
                val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
                Text(
                    "Today, ${timeFmt.format(Date(startMs))} → ${timeFmt.format(Date(endMs))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookRadioRow(
    book: Book,
    selected: Boolean,
    highlighted: Boolean,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted && selected)
                MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Spacer(Modifier.width(4.dp))
            CoverTile(book)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    book.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                book.author?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun CoverTile(book: Book) {
    val shape = RoundedCornerShape(4.dp)
    val coverUrl = book.coverUrl
    if (coverUrl != null) {
        androidx.compose.foundation.Image(
            painter = coil.compose.rememberAsyncImagePainter(coverUrl),
            contentDescription = null,
            modifier = Modifier.size(width = 36.dp, height = 50.dp).clip(shape),
        )
    } else {
        val bg = Color(android.graphics.Color.parseColor(BookCoverPalette.colorHexFor(book.title)))
        Box(
            modifier = Modifier.size(width = 36.dp, height = 50.dp).clip(shape).background(bg),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                BookCoverPalette.letterFor(book.title),
                style = TextStyle(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = Color.White,
                ),
            )
        }
    }
}

@Composable
private fun AppLetterTile(appName: String) {
    val hex = AppPresets.ALL.firstOrNull { it.displayName.equals(appName, ignoreCase = true) }?.brandHex
        ?: "#7C5A3C"
    val bg = Color(android.graphics.Color.parseColor(hex))
    Box(
        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(6.dp)).background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            appName.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
            style = TextStyle(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = Color.White,
            ),
        )
    }
}

@Composable
private fun AddBookTile(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Text(
            "+ Add new book",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
