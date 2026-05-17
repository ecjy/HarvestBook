package com.example.harvestbook.ui.manual

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.prefs.ActiveSession
import com.example.harvestbook.util.SessionPhotoStore
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StopHardcopySheet(
    viewModel: ManualSessionViewModel,
    active: ActiveSession,
    book: Book?,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val photoStore = remember { SessionPhotoStore(context) }
    var pendingFile by remember { mutableStateOf<File?>(null) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var notes by remember { mutableStateOf("") }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            photoUri = pendingFile?.let { photoStore.uriFor(it) }
        } else {
            pendingFile?.delete()
            pendingFile = null
        }
    }

    val nowMs = remember { System.currentTimeMillis() }
    val elapsedMin = ((nowMs - active.startEpochMs) / 60_000).coerceAtLeast(0)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
            Text("Save reading session", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                com.example.harvestbook.feature.library.BookCover(
                    title = book?.title ?: "Hardcopy",
                    coverUrl = book?.coverUrl,
                    width = 48.dp,
                    height = 66.dp,
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(book?.title ?: "Hardcopy book", style = MaterialTheme.typography.titleMedium)
                    book?.author?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text("$elapsedMin min", style = MaterialTheme.typography.bodyLarge)
                }
            }
            Spacer(Modifier.height(16.dp))

            Text("Bookmark photo (optional)", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            val uri = photoUri
            if (uri != null) {
                Image(
                    painter = rememberAsyncImagePainter(uri),
                    contentDescription = "Bookmark photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                )
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = {
                    photoUri = null
                    pendingFile?.delete()
                    pendingFile = null
                }) { Text("Retake") }
            } else {
                OutlinedButton(
                    onClick = {
                        val f = photoStore.createPhotoFile()
                        pendingFile = f
                        launcher.launch(photoStore.uriFor(f))
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("📷 Take photo of last page") }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                "NOTES (OPTIONAL)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                placeholder = { Text("Highlights, thoughts, page you stopped on…") },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
            )

            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth()) {
                TextButton(onClick = onDismiss) { Text("Keep reading") }
                Spacer(Modifier.weight(1f))
                Button(onClick = {
                    viewModel.stopTimer(active, photoUri?.toString(), notes.ifBlank { null }, onDismiss)
                }) { Text("Save") }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
