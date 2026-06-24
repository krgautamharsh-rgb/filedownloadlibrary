package com.example.filedownloadlibrary.ImageLibrary.imagelib

import android.content.Context
import com.example.filedownloadlibrary.ImageLibrary.imagelib.cache.ImageCache
import com.example.filedownloadlibrary.ImageLibrary.imagelib.loader.ImageLoader

/**
 * Main entry point for the Image Library.
 *
 * Usage:
 *   // Initialize once (e.g. in Application.onCreate)
 *   ImageLib.init(applicationContext)
 *
 *   // Load an image
 *   ImageLib.with(context)
 *       .load("https://example.com/photo.jpg")
 *       .resize(300, 300)
 *       .format(ImageFormat.RGB_565)
 *       .into(imageView)
 *
 * Configuration:
 *   ImageLib.init(applicationContext) {
 *       memoryCacheSize = 32 * 1024 * 1024  // 32 MB
 *       diskCacheSize = 100L * 1024 * 1024  // 100 MB
 *   }
 */
object ImageLib {

    @Volatile
    private var requestManager: RequestManager? = null

    @Volatile
    private var imageCache: ImageCache? = null

    fun init(context: Context, config: Config.() -> Unit = {}) {
        synchronized(this) {
            if (requestManager != null) return

            val cfg = Config().apply(config)
            val appContext = context.applicationContext

            val cache = ImageCache(appContext, cfg.memoryCacheSize)
            val loader = ImageLoader(appContext, diskCacheMaxSize = cfg.diskCacheSize)
            val manager = RequestManager(cache, loader)

            imageCache = cache
            requestManager = manager
        }
    }

    fun with(context: Context): ImageRequest {
        val manager = requestManager ?: run {
            // Auto-init with defaults if not explicitly initialized
            init(context)
            requestManager!!
        }
        return ImageRequest(manager)
    }

    fun clearMemoryCache() {
        imageCache?.evictAll()
    }

    fun shutdown() {
        synchronized(this) {
            requestManager?.shutdown()
            imageCache?.evictAll()
            requestManager = null
            imageCache = null
        }
    }

    class Config {
        /** In-memory cache size in bytes. Null = 1/8th of app memory (default). */
        var memoryCacheSize: Int? = null

        /** Disk cache size in bytes. Default: 250 MB. */
        var diskCacheSize: Long = 250L * 1024 * 1024
    }
}
