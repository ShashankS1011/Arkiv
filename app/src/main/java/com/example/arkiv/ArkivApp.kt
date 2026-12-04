package com.example.arkiv

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.SvgDecoder
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.arkiv.data.api.RetrofitClient

class ArkivApp : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        RetrofitClient.initCache(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                add(SvgDecoder.Factory())
            }
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(50 * 1024 * 1024L)
                    .build()
            }
            .crossfade(true)
            .build()
    }
}
