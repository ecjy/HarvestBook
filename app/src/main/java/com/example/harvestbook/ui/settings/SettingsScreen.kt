package com.example.harvestbook.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.Card
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val apps by viewModel.apps.collectAsState(initial = emptyList())
    val granted = viewModel.isUsageGranted()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", style = MaterialTheme.typography.headlineMedium) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Text("TRACKED APPS", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                apps.forEach { app ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val brand = com.example.harvestbook.core.domain.model.AppPresets.ALL
                                .firstOrNull { it.packageName == app.packageName }?.brandHex
                                ?: "#7C5A3C"
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(MaterialTheme.shapes.small)
                                    .background(Color(android.graphics.Color.parseColor(brand))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = app.displayName.first().uppercaseChar().toString(),
                                    color = Color.White,
                                    style = TextStyle(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 16.sp,
                                    ),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                app.displayName,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Switch(
                                checked = app.enabled,
                                onCheckedChange = { viewModel.setEnabled(app.packageName, it) },
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("DAILY GOAL", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            val goal by viewModel.goal.collectAsState(initial = com.example.harvestbook.prefs.DailyGoal(30, 18))
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Reading goal", Modifier.weight(1f))
                        Text("${goal.minutes} min/day", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        listOf(15, 30, 45, 60, 90).forEach { mins ->
                            val selected = goal.minutes == mins
                            TextButton(
                                onClick = { viewModel.setGoalMinutes(mins) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    "$mins",
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = if (selected) MaterialTheme.typography.titleMedium
                                        else MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Reminder", Modifier.weight(1f))
                        Text(
                            "%02d:00".format(goal.reminderHour),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        listOf(15, 17, 18, 20, 21).forEach { hour ->
                            val selected = goal.reminderHour == hour
                            TextButton(
                                onClick = { viewModel.setGoalHour(hour) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    "${hour}h",
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = if (selected) MaterialTheme.typography.titleMedium
                                        else MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("PERMISSIONS", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Card(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Usage access", Modifier.weight(1f))
                    Text(if (granted) "granted ✓" else "off")
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = {
                        context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                    }) { Text("Open") }
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("BACKGROUND TRACKING", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            val batteryOptimized = viewModel.isBatteryOptimized()
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Battery optimization", Modifier.weight(1f))
                        Text(if (batteryOptimized) "restricted ⚠" else "allowed ✓")
                    }
                    if (batteryOptimized) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Android restricts Booklog in the background, so reading sessions may only sync when you open the app. Tap below → Battery → Unrestricted.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(8.dp))
                        androidx.compose.material3.Button(
                            onClick = { viewModel.openBatterySettings() },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Open battery settings") }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            val syncStatus by viewModel.syncStatus.collectAsState()
            androidx.compose.material3.OutlinedButton(
                onClick = { viewModel.syncNow() },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Sync now") }
            syncStatus?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(24.dp))
            Text("ABOUT", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Text("Booklog v1.0", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
