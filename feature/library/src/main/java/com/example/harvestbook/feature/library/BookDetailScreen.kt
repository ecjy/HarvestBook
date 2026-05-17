package com.example.harvestbook.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
            context.startActivity(intent)
        } else {
            scope.launch { snackbar.showSnackbar("Couldn't launch — app not installed?") }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(book?.title ?: "") },
                navigationIcon = { IconButton(onClick = onBack) { Text("←") } },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
        ) {
            book?.coverUrl?.let { url ->
                Spacer(Modifier.height(8.dp))
                androidx.compose.foundation.Image(
                    painter = coil.compose.rememberAsyncImagePainter(url),
                    contentDescription = null,
                    modifier = Modifier.size(width = 120.dp, height = 180.dp),
                )
                Spacer(Modifier.height(8.dp))
            }
            book?.author?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }

            // Launch in reader app
            Spacer(Modifier.height(16.dp))
            val defaultPkg = book?.defaultPackageName
            val defaultPreset = defaultPkg?.let { pkg ->
                AppPresets.ALL.firstOrNull { it.packageName == pkg }
            }
            if (defaultPkg != null) {
                Button(
                    onClick = { launchPackage(defaultPkg) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("📖 Open in ${defaultPreset?.displayName ?: defaultPkg}") }
                TextButton(onClick = { showChooser = true }) { Text("Change app") }
            } else {
                OutlinedButton(
                    onClick = { showChooser = true },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("📖 Open this book…") }
            }

            Spacer(Modifier.height(16.dp))
            val total = sessions.sumOf { it.endEpochMs - it.startEpochMs }
            Text(
                "${formatDuration(total)} · ${sessions.size} sessions",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(16.dp))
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
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sessions, key = { it.id }) { s ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            val isHardcopy = s.source == com.example.harvestbook.core.domain.model.SessionSource.MANUAL
                            Text(
                                "${if (isHardcopy) "📖 " else ""}${formatDuration(s.endEpochMs - s.startEpochMs)}",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                formatTimeRange(s.startEpochMs, s.endEpochMs),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            s.photoUri?.let { uri ->
                                androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
                                androidx.compose.foundation.Image(
                                    painter = coil.compose.rememberAsyncImagePainter(uri),
                                    contentDescription = "Bookmark photo",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp),
                                )
                            }
                        }
                    }
                }
            }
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
