package com.example.harvestbook.feature.onboarding.screen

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.harvestbook.feature.onboarding.AppRow
import com.example.harvestbook.feature.onboarding.OnboardingViewModel

@Composable
fun PickAppsScreen(
    viewModel: OnboardingViewModel,
    onDone: () -> Unit,
) {
    val rows by viewModel.rows.collectAsState()
    Scaffold(
        bottomBar = {
            Box(Modifier.fillMaxWidth().padding(24.dp)) {
                Button(
                    onClick = { viewModel.commitSelections(onDone) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Done →") }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
        ) {
            Text("●●●", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(16.dp))
            Text("Which apps do you read in?", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(
                "Toggle on the apps you use to read. You can change this later.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(16.dp))
            if (rows.isEmpty()) {
                Text(
                    "We didn't find any supported reader apps installed. Install Kindle, Libby, Kobo, Google Play Books, or Moon+ Reader, then come back.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(rows, key = { it.preset.packageName }) { row ->
                        AppToggleRow(row = row, onToggle = { viewModel.toggle(row.preset.packageName) })
                    }
                }
            }
        }
    }
}

@Composable
private fun AppToggleRow(row: AppRow, onToggle: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(Color(android.graphics.Color.parseColor(row.preset.brandHex))),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = row.preset.displayName.first().uppercaseChar().toString(),
                    style = androidx.compose.ui.text.TextStyle(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = Color.White,
                    ),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(row.preset.displayName, style = MaterialTheme.typography.titleMedium)
            }
            Switch(
                checked = row.selected,
                onCheckedChange = { onToggle() },
            )
        }
    }
}
