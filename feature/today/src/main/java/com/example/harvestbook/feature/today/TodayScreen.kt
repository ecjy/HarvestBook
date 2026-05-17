package com.example.harvestbook.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.usecase.TodaySummary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    onClickUnattributed: (sessionId: Long) -> Unit,
    onClickSettings: () -> Unit,
    headerSlot: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
) {
    val summary by viewModel.summary.collectAsState(initial = null)
    val permissionGranted = viewModel.isUsagePermissionGranted()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("HarvestBook") },
                actions = {
                    IconButton(onClick = onClickSettings) { Text("⚙") }
                },
            )
        },
        floatingActionButton = floatingActionButton,
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            headerSlot()
            if (!permissionGranted) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("⚠ Usage access is off", style = MaterialTheme.typography.titleMedium)
                        Text("We can't track without it.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Today", style = MaterialTheme.typography.titleLarge)
            val today = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
            Text(today, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))

            val s = summary
            when {
                s == null -> Text("Loading…")
                s.totalDurationMs == 0L && s.unattributedCount == 0 -> EmptyToday()
                else -> TodayContent(s, viewModel::displayNameFor, onClickUnattributed)
            }
        }
    }
}

@Composable
private fun TodayContent(
    s: TodaySummary,
    pkgDisplayName: (String) -> String,
    onClickUnattributed: (Long) -> Unit,
) {
    Column {
        Card(Modifier.fillMaxWidth()) {
            Column(
                Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(formatDuration(s.totalDurationMs), fontSize = 36.sp)
                val nBooks = s.byBook.size
                val nSessions = s.confirmedSessions.size + s.unattributedCount
                Text(
                    "across $nSessions sessions · $nBooks books",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        if (s.unattributedCount > 0) {
            Text(
                "⚠ ${s.unattributedCount} session${if (s.unattributedCount > 1) "s" else ""} " +
                    "need${if (s.unattributedCount == 1) "s" else ""} a book",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.heightIn(max = 300.dp),
            ) {
                items(s.unattributedSessions, key = { it.id }) { ses ->
                    UnattributedCard(ses, pkgDisplayName, onClickUnattributed)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        if (s.confirmedSessions.isNotEmpty()) {
            Text("Sessions", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(s.confirmedSessions, key = { it.id }) { ses ->
                    val book = s.byBook.firstOrNull { bs -> bs.sessions.any { it.id == ses.id } }?.book
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(book?.title ?: "(no book)", style = MaterialTheme.typography.titleMedium)
                            book?.author?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                            val sourceLabel = if (ses.source == com.example.harvestbook.core.domain.model.SessionSource.MANUAL)
                                "📖 Hardcopy" else pkgDisplayName(ses.packageName)
                            Text(
                                "$sourceLabel · ${formatDuration(ses.durationMs)}",
                                style = MaterialTheme.typography.labelMedium,
                            )
                            Text(
                                formatTimeRange(ses.startEpochMs, ses.endEpochMs),
                                style = MaterialTheme.typography.labelMedium,
                            )
                            ses.photoUri?.let { uri ->
                                Spacer(Modifier.height(8.dp))
                                androidx.compose.foundation.Image(
                                    painter = coil.compose.rememberAsyncImagePainter(uri),
                                    contentDescription = "Bookmark photo",
                                    modifier = Modifier.fillMaxWidth().height(160.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UnattributedCard(
    ses: ReadingSession,
    pkgDisplayName: (String) -> String,
    onClick: (Long) -> Unit,
) {
    Card(
        onClick = { onClick(ses.id) },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "${pkgDisplayName(ses.packageName)} · ${formatDuration(ses.durationMs)}",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(formatTimeRange(ses.startEpochMs, ses.endEpochMs), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun EmptyToday() {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("📖", fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))
        Text("No reading tracked yet", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Open Kindle, Libby, or one of your tracked apps. We'll detect it.",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private fun formatDuration(ms: Long): String {
    val totalMin = ms / 60_000
    val h = totalMin / 60
    val m = totalMin % 60
    return if (h > 0) "${h}h ${m}m" else "${m} min"
}

private fun formatTimeRange(startMs: Long, endMs: Long): String {
    val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
    return "${fmt.format(Date(startMs))} → ${fmt.format(Date(endMs))}"
}
