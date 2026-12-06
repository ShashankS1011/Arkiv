package com.example.arkiv.utils

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

object VideoPlayerHelper {

    fun playVideoStream(context: Context, videoUrl: String, title: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(videoUrl.toUri(), "video/*")
                putExtra(Intent.EXTRA_TITLE, title)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }
}
