package com.example.harvestbook.ui.manual

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.unit.dp
import com.example.harvestbook.feature.library.AddBookDialog
import com.example.harvestbook.feature.library.BookCover

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartHardcopySheet(
    viewModel: ManualSessionViewModel,
    searchClient: com.example.harvestbook.core.domain.search.BookSearchClient,
    onDismiss: () -> Unit,
    onStarted: () -> Unit,
) {
    val state by viewModel.startState.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
            Text("Start a hardcopy session", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(
                "Track time reading a physical book. Photo at the end is optional but useful as a bookmark.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(16.dp))

            if (state.books.isEmpty()) {
                Text("Your library is empty. Add a book first:",
                    style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Button(onClick = { showAdd = true }) { Text("+ Add book") }
            } else {
                Text("Pick a book", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(state.books, key = { it.id }) { book ->
                        val isSelected = state.selectedBookId == book.id
                        val isDefault = state.defaultBookId == book.id
                        Card(
                            onClick = { viewModel.selectBook(book.id) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected)
                                    MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(selected = isSelected, onClick = { viewModel.selectBook(book.id) })
                                Spacer(Modifier.width(4.dp))
                                BookCover(title = book.title, coverUrl = book.coverUrl, width = 36.dp, height = 50.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(book.title, style = MaterialTheme.typography.titleMedium)
                                    book.author?.let {
                                        Text(
                                            it,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                if (isDefault) Text("⭐", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { showAdd = true }) { Text("+ Add new book") }
            }

            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth()) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = { viewModel.startTimer(onStarted) },
                    enabled = state.selectedBookId != null,
                ) { Text("Start reading ▶") }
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
