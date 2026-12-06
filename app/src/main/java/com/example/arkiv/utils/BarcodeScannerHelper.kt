package com.example.arkiv.utils

import android.content.Intent
import android.provider.MediaStore

object BarcodeScannerHelper {

    fun createCameraScanIntent(): Intent {
        return Intent(MediaStore.ACTION_IMAGE_CAPTURE)
    }

    fun formatIsbnQuery(rawIsbn: String): String {
        val cleanIsbn = rawIsbn.replace("-", "").replace(" ", "").trim()
        return "isbn:$cleanIsbn"
    }
}
