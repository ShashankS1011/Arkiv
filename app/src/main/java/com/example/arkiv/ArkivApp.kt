package com.example.arkiv

import android.app.Application
import com.example.arkiv.data.api.RetrofitClient

class ArkivApp : Application() {

    override fun onCreate() {
        super.onCreate()
        RetrofitClient.initCache(this)
    }
}
