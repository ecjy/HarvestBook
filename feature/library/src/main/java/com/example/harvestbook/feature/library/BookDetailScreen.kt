package com.example.harvestbook.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.harvestbook.core.domain.model.AppPresets
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(viewModel: BookDetailViewModel, onBack: () -> Unit) {
    val book by viewModel.book.collectAsState(initial = null)
    val sessions by viewModel.sessionsFlow.collectAsState(initial = emptyList())
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showChooser by remember { mutableStateOf(false) }

    fun launchPackage(pkg: String) {
        val intent = context.packageManager.getLaunchIntentForPackage(pkg)
        if (intent != null) {
            // Pre-assign this book as "expected" for the next reading session
            // in that app, so we can auto-fill the attribution prompt.
            viewModel.markReading(pkg)
            context.startActivity(intent)
        } else {
            scope.launch { snackbar.showSnackbar("Couldn't launch — app not installed?") }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = { IconButton(onClick = onBack) { Text("←") } },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
        ) {
            book?.let { b ->
                Row(verticalAlignment = Alignment.Top) {
                    BookCover(title = b.title, coverUrl = b.coverUrl, width = 96.dp, height = 144.dp)
                    Spacer(Modifier.size(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(b.title, style = MaterialTheme.typography.headlineMedium)
                        b.author?.let {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                it,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))

                val total = sessions.sumOf { it.endEpochMs - it.startEpochMs }
                val lastRead = sessions.maxOfOrNull { it.endEpochMs }
                StatRow(total = total, sessionCount = sessions.size, lastReadMs = lastRead)

                Spacer(Modifier.height(20.dp))

                // Launch in reader app
                val defaultPkg = b.defaultPackageName
                val defaultPreset = defaultPkg?.let { pkg ->
                    AppPresets.ALL.firstOrNull { it.packageName == pkg }
                }
                if (defaultPkg != null) {
                    Button(
                        onClick = { launchPackage(defaultPkg) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    ) { Text("📖  Open in ${defaultPreset?.displayName ?: defaultPkg}") }
                    TextButton(onClick = { showChooser = true }) { Text("Change app") }
                } else {
                    OutlinedButton(
                        onClick = { showChooser = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    ) { Text("📖  Open this book…") }
                }

                Spacer(Modifier.height(24.dp))
                Text(
                    "SESSIONS",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
            }

            if (showChooser) {
                AppChooserDialog(
                    onPick = { preset ->
                        viewModel.setDefault(preset.packageName)
                        showChooser = false
                        launchPackage(preset.packageName)
                    },
                    onCancel = { showChooser = false },
                )
            }

            var editingSessionId by remember { mutableStateOf<Long?>(null) }
            var editingNotesText by remember { mutableStateOf("") }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sessions, key = { it.id }) { s ->
                    Card(
                        Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            val isHardcopy = s.source == com.example.harvestbook.core.domain.model.SessionSource.MANUAL
                            val appLabel = if (isHardcopy) "Hardcopy"
                                else AppPresets.ALL.firstOrNull { it.packageName == s.packageName }?.displayName
                                    ?: s.packageName
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "$appLabel  ·  ${formatDuration(s.endEpochMs - s.startEpochMs)}",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        formatTimeRange(s.startEpochMs, s.endEpochMs),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                TextButton(onClick = {
                                    editingSessionId = s.id
                                    editingNotesText = s.notes ?: ""
                                }) {
                                    Text(if (s.notes.isNullOrBlank()) "+ Note" else "Edit")
                                }
                            }
                            s.notes?.takeIf { it.isNotBlank() }?.let {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "“$it”",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            s.photoUri?.let { uri ->
                                Spacer(Modifier.height(8.dp))
                                androidx.compose.foundation.Image(
                                    painter = coil.compose.rememberAsyncImagePainter(uri),
                                    contentDescription = "Bookmark photo",
                                    modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(8.dp)),
                                )
                            }
                        }
                    }
                }
            }

            if (editingSessionId != null) {
                androidx.compose.ui.window.Dialog(onDismissRequest = { editingSessionId = null }) {
                    Card(Modifier.padding(8.dp)) {
                        Column(Modifier.padding(20.dp)) {
                            Text("Edit notes", style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(12.dp))
                            androidx.compose.material3.OutlinedTextField(
                                value = editingNotesText,
                                onValueChange = { editingNotesText = it },
                                placeholder = { Text("Highlights, thoughts, page you stopped on…") },
                                minLines = 3,
                                maxLines = 6,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { editingSessionId = null }) { Text("Cancel") }
                                Spacer(Modifier.size(8.dp))
                                Button(onClick = {
                                    val id = editingSessionId!!
                                    viewModel.saveNotes(id, editingNotesText.ifBlank { null })
                                    editingSessionId = null
                                }) { Text("Save") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(total: Long, sessionCount: Int, lastReadMs: Long?) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatCell(value = formatDuration(total), label = "total", weight = 1f)
        StatCell(value = "$sessionCount", label = "sessions", weight = 1f)
        StatCell(value = lastReadMs?.let { relativeDay(it) } ?: "—", label = "last", weight = 1f)
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.StatCell(value: String, label: String, weight: Float) {
    Card(
        modifier = Modifier.weight(weight),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalMin = ms / 60_000
    val h = totalMin / 60
    val m = totalMin % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

private fun formatTimeRange(startMs: Long, endMs: Long): String {
    val startFmt = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
    val endFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
    return "${startFmt.format(Date(startMs))} → ${endFmt.format(Date(endMs))}"
}

private fun relativeDay(epochMs: Long): String {
    val nowMs = System.currentTimeMillis()
    val days = (nowMs - epochMs) / (1000L * 60 * 60 * 24)
    return when {
        days <= 0 -> "today"
        days == 1L -> "yesterday"
        days < 7 -> "${days}d ago"
        days < 30 -> "${days / 7}w ago"
        else -> "${days / 30}mo ago"
    }
}
