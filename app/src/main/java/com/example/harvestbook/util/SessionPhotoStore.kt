package com.example.harvestbook.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SessionPhotoStore(private val context: Context) {
    private val dir: File by lazy {
        File(context.filesDir, "session_photos").apply { mkdirs() }
    }

    fun createPhotoFile(): File {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())
        return File(dir, "session_$stamp.jpg")
    }

    fun uriFor(file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
