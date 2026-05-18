package com.example.harvestbook.feature.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WbSunny
import com.example.harvestbook.core.domain.model.AppPresets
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
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(
                                com.example.harvestbook.feature.today.R.drawable.booklog_logo
                            ),
                            contentDescription = "Booklog",
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            "ooklog",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.offset(x = (-6).dp, y = 3.dp),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onClickSettings) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Outlined.WbSunny,
                            contentDescription = "Settings",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        floatingActionButton = floatingActionButton,
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            if (!permissionGranted) {
                PermissionBanner()
                Spacer(Modifier.height(12.dp))
            }
            headerSlot()
            Spacer(Modifier.height(4.dp))
            Text("Today", style = MaterialTheme.typography.headlineLarge)
            Text(
                SimpleDateFormat("EEE · MMM d", Locale.getDefault()).format(Date()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))

            val s = summary
            when {
                s == null -> Text("Loading…", style = MaterialTheme.typography.bodyMedium)
                s.totalDurationMs == 0L && s.unattributedCount == 0 -> EmptyToday()
                else -> TodayContent(s, viewModel::displayNameFor, onClickUnattributed)
            }
        }
    }
}

@Composable
private fun PermissionBanner() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Usage access is off", style = MaterialTheme.typography.titleSmall)
            Text("We can't track without it.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun TodayContent(
    s: TodaySummary,
    pkgDisplayName: (String) -> String,
    onClickUnattributed: (Long) -> Unit,
) {
    HeroTimeCard(s)
    Spacer(Modifier.height(16.dp))

    if (s.unattributedCount > 0) {
        UnattributedSection(s, pkgDisplayName, onClickUnattributed)
        Spacer(Modifier.height(16.dp))
    }

    if (s.confirmedSessions.isNotEmpty()) {
        SectionHeader("SESSIONS")
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(s.confirmedSessions, key = { it.id }) { ses ->
                val book = s.byBook.firstOrNull { bs -> bs.sessions.any { it.id == ses.id } }?.book
                SessionRow(
                    title = book?.title ?: "(no book)",
                    author = book?.author,
                    coverUrl = book?.coverUrl,
                    appName = if (ses.source == com.example.harvestbook.core.domain.model.SessionSource.MANUAL)
                        "Hardcopy" else pkgDisplayName(ses.packageName),
                    durationMs = ses.durationMs,
                    startMs = ses.startEpochMs,
                    endMs = ses.endEpochMs,
                    photoUri = ses.photoUri,
                    notes = ses.notes,
                )
            }
        }
    }
}

@Composable
private fun HeroTimeCard(s: TodaySummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(20.dp)) {
            SectionHeader("TIME READ")
            Spacer(Modifier.height(8.dp))
            val totalMin = s.totalDurationMs / 60_000
            val hours = totalMin / 60
            val mins = totalMin % 60
            Row(verticalAlignment = Alignment.Bottom) {
                if (hours > 0) {
                    Text(
                        "$hours",
                        style = MaterialTheme.typography.displayLarge,
                    )
                    Text(
                        "h ",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
                Text(
                    "$mins",
                    style = MaterialTheme.typography.displayLarge,
                )
                Text(
                    " min",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            val nBooks = s.byBook.size
            val nSessions = s.confirmedSessions.size + s.unattributedCount
            Text(
                "$nSessions sessions  ·  $nBooks books",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun UnattributedSection(
    s: TodaySummary,
    pkgDisplayName: (String) -> String,
    onClickUnattributed: (Long) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("⚠", color = MaterialTheme.colorScheme.tertiary)
                Spacer(Modifier.width(8.dp))
                Text(
                    "${s.unattributedCount} session${if (s.unattributedCount != 1) "s" else ""} need${if (s.unattributedCount == 1) "s" else ""} a book",
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.heightIn(max = 240.dp),
            ) {
                items(s.unattributedSessions, key = { it.id }) { ses ->
                    UnattributedRow(ses, pkgDisplayName(ses.packageName), onClickUnattributed)
                }
            }
        }
    }
}

@Composable
private fun UnattributedRow(
    ses: ReadingSession,
    appName: String,
    onClick: (Long) -> Unit,
) {
    Card(
        onClick = { onClick(ses.id) },
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppLetterTile(appName)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "$appName  ·  ${formatDuration(ses.durationMs)}",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    formatTimeRange(ses.startEpochMs, ses.endEpochMs),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                "Pick →",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun SessionRow(
    title: String,
    author: String?,
    coverUrl: String?,
    appName: String,
    durationMs: Long,
    startMs: Long,
    endMs: Long,
    photoUri: String?,
    notes: String?,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            BookCover(title = title, coverUrl = coverUrl)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                author?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "$appName  ·  ${formatDuration(durationMs)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    formatTimeRange(startMs, endMs),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                notes?.takeIf { it.isNotBlank() }?.let {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "“$it”",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        photoUri?.let { uri ->
            androidx.compose.foundation.Image(
                painter = coil.compose.rememberAsyncImagePainter(uri),
                contentDescription = "Bookmark photo",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
            )
        }
    }
}

@Composable
private fun AppLetterTile(appName: String) {
    val letter = appName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    val bg = appColorFor(appName)
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = letter,
            style = TextStyle(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = Color.White,
            ),
        )
    }
}

private fun appColorFor(name: String): Color {
    val hex = AppPresets.ALL.firstOrNull { it.displayName.equals(name, ignoreCase = true) }?.brandHex
        ?: "#7C5A3C"
    return Color(android.graphics.Color.parseColor(hex))
}

@Composable
fun SectionHeader(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun EmptyToday() {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Card(
            modifier = Modifier.size(96.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("📖", fontSize = 44.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("No reading tracked yet", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Open Kindle, Libby, or one of your\ntracked apps. We'll detect it.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

private fun formatDuration(ms: Long): String {
    val totalMin = ms / 60_000
    val h = totalMin / 60
    val m = totalMin % 60
    return if (h > 0) "${h}h ${m}m" else "$m min"
}

private fun formatTimeRange(startMs: Long, endMs: Long): String {
    val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
    return "${fmt.format(Date(startMs))} → ${fmt.format(Date(endMs))}"
}
