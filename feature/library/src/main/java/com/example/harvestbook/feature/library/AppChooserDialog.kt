package com.example.harvestbook.feature.library

import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.harvestbook.core.domain.model.AppPreset
import com.example.harvestbook.core.domain.model.AppPresets

@Composable
fun AppChooserDialog(
    onPick: (AppPreset) -> Unit,
    onCancel: () -> Unit,
) {
    val context = LocalContext.current
    val installed = remember {
        val pm = context.packageManager
        AppPresets.ALL.distinctBy { it.packageName }.filter { preset ->
            runCatching {
                pm.getApplicationInfo(preset.packageName, 0)
                true
            }.getOrDefault(false)
        }
    }

    Dialog(onDismissRequest = onCancel) {
        Card(Modifier.padding(8.dp)) {
            Column(Modifier.padding(20.dp)) {
                Text("Open this book in…", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                if (installed.isEmpty()) {
                    Text(
                        "No supported reader apps installed.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(installed, key = { it.packageName }) { preset ->
                            Card(
                                onClick = { onPick(preset) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(MaterialTheme.shapes.small)
                                            .background(Color(android.graphics.Color.parseColor(preset.brandHex))),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            preset.displayName.first().uppercaseChar().toString(),
                                            color = Color.White,
                                            style = androidx.compose.ui.text.TextStyle(
                                                fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                                fontSize = 14.sp,
                                            ),
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(preset.displayName, style = MaterialTheme.typography.titleMedium)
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
