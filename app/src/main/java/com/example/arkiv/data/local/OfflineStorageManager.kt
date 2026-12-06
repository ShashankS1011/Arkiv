package com.example.arkiv.data.local

import android.content.Context
import android.os.Environment
import java.io.File

data class OfflineFile(
    val file: File,
    val name: String,
    val sizeBytes: Long,
    val mimeType: String
)

class OfflineStorageManager(private val context: Context) {

    fun getDownloadedFiles(): List<OfflineFile> {
        val downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!downloadDir.exists() || !downloadDir.isDirectory) return emptyList()

        val files = downloadDir.listFiles() ?: return emptyList()
        return files.filter { it.isFile && (it.name.contains("arkiv", ignoreCase = true) || it.name.endsWith(".pdf") || it.name.endsWith(".mp3")) }
            .map { f ->
                val extension = f.extension.lowercase()
                val mime = when (extension) {
                    "pdf" -> "application/pdf"
                    "mp3" -> "audio/mpeg"
                    "mp4" -> "video/mp4"
                    else -> "application/octet-stream"
                }
                OfflineFile(file = f, name = f.name, sizeBytes = f.length(), mimeType = mime)
            }
    }

    fun getUsedStorageBytes(): Long {
        return getDownloadedFiles().sumOf { it.sizeBytes }
    }
}
