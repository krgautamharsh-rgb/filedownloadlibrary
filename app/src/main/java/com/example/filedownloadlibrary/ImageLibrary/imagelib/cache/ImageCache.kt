package com.example.filedownloadlibrary.ImageLibrary.imagelib.cache

import android.app.ActivityManager
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.util.LruCache
import com.example.filedownloadlibrary.ImageLibrary.imagelib.ImageKey

/**
 * In-memory LRU cache for decoded Bitmaps.
 * Default size: 1/8th of available app memory (per Google recommendation).
 * Registers a low-memory callback to trim the cache when the system is under pressure.
 */
class ImageCache(context: Context, maxSizeBytes: Int? = null) {

    private val cache: LruCache<ImageKey, Bitmap>

    init {
        val size = maxSizeBytes ?: run {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memoryClass = am.memoryClass // in MB
            (memoryClass * 1024 * 1024) / 8
        }

        cache = object : android.util.LruCache<ImageKey, Bitmap>(size) {
            override fun sizeOf(key: ImageKey, value: Bitmap): Int {
                return value.byteCount
            }
        }

        // Purge cache on low-memory callbacks
        context.applicationContext.registerComponentCallbacks(object : ComponentCallbacks2 {
            override fun onConfigurationChanged(newConfig: Configuration) {}

            override fun onLowMemory() {
                evictAll()
            }

            override fun onTrimMemory(level: Int) {
                when {
                    level >= ComponentCallbacks2.TRIM_MEMORY_MODERATE -> evictAll()
                    level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND -> trimToSize(maxSize() / 2)
                }
            }
        })
    }

    fun get(key: ImageKey): Bitmap? = cache.get(key)

    fun put(key: ImageKey, bitmap: Bitmap) {
        cache.put(key, bitmap)
    }

    fun remove(key: ImageKey) {
        cache.remove(key)
    }

    fun evictAll() {
        cache.evictAll()
    }

    fun trimToSize(size: Int) {
        cache.trimToSize(size)
    }

    fun maxSize(): Int = cache.maxSize()

    fun size(): Int = cache.size()
}
