package com.rene.musicpp

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.rene.musicpp.ui.theme.Appearance

/** Configura las portadas: caché en memoria y en disco para que la lista vaya fluida. */
class MusicPPApplication : Application(), ImageLoaderFactory {
    override fun onCreate() {
        super.onCreate()
        Appearance.init(this)
    }

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .crossfade(false)
            .memoryCache {
                MemoryCache.Builder(this).maxSizePercent(0.20).build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("portadas"))
                    .maxSizeBytes(64L * 1024 * 1024)
                    .build()
            }
            .respectCacheHeaders(false)
            .build()
}
