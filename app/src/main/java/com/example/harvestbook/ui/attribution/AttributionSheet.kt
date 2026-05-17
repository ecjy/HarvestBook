package com.example.harvestbook.ui.attribution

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
import com.example.harvestbook.core.domain.model.AppPresets
import com.example.harvestbook.feature.library.AddBookDialog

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
        Column(Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
            Text("What did you read?", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            state.session?.let { s ->
                val pkgDisplay = AppPresets.ALL.firstOrNull { it.packageName == s.packageName }?.displayName
                    ?: s.packageName
                Text(
                    "$pkgDisplay · ${(s.endEpochMs - s.startEpochMs) / 60_000} min",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(16.dp))
            if (state.books.isEmpty()) {
                Text("Your bookshelf is empty. Add your first book:",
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
                            onClick = { viewModel.select(book.id) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected)
                                    MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { viewModel.select(book.id) },
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(book.title, style = MaterialTheme.typography.titleMedium)
                                    book.author?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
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
                TextButton(onClick = { viewModel.skip(onDone) }) { Text("Wasn't reading") }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = { viewModel.confirm(onDone) },
                    enabled = state.selectedBookId != null,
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
