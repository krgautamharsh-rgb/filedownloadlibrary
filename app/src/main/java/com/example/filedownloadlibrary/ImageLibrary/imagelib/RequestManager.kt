package com.example.filedownloadlibrary.ImageLibrary.imagelib

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import com.example.filedownloadlibrary.ImageLibrary.imagelib.cache.ImageCache
import com.example.filedownloadlibrary.ImageLibrary.imagelib.loader.ImageLoadException
import com.example.filedownloadlibrary.ImageLibrary.imagelib.loader.ImageLoader
import com.example.filedownloadlibrary.ImageLibrary.imagelib.target.ImageTarget
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Accepts ImageRequests, checks the memory cache, and dispatches loading to a background
 * thread pool. Delivers results on the main thread.
 */
class RequestManager(
    private val imageCache: ImageCache,
    private val imageLoader: ImageLoader,
    private val executor: ExecutorService = Executors.newFixedThreadPool(
        Runtime.getRuntime().availableProcessors().coerceAtLeast(2)
    )
) {

    private val mainHandler = Handler(Looper.getMainLooper())

    fun enqueue(request: ImageRequest) {
        val key = request.toKey()
        val target = request.target ?: return

        // 1. Check memory cache on the calling thread (fast path)
        val cached = imageCache.get(key)
        if (cached != null) {
            deliverOnMain { target.onImageLoaded(cached) }
            return
        }

        // 2. Notify target that loading has started
        deliverOnMain { target.onLoadStarted() }

        // 3. Load in background
        executor.execute {
            try {
                // Double-check cache (another thread may have loaded it)
                val doubleCheck = imageCache.get(key)
                if (doubleCheck != null) {
                    deliverResult(target, doubleCheck)
                    return@execute
                }

                val bitmap: Bitmap = imageLoader.load(key)

                // Store in memory cache
                imageCache.put(key, bitmap)

                deliverResult(target, bitmap)
            } catch (e: ImageLoadException) {
                deliverError(target, e.message ?: "Unknown error")
            } catch (e: Exception) {
                deliverError(target, e.message ?: "Unknown error")
            }
        }
    }

    private fun deliverResult(target: ImageTarget, bitmap: Bitmap) {
        deliverOnMain {
            if (target.isValid()) {
                target.onImageLoaded(bitmap)
            }
        }
    }

    private fun deliverError(target: ImageTarget, error: String) {
        deliverOnMain {
            if (target.isValid()) {
                target.onLoadFailed(error)
            }
        }
    }

    private fun deliverOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    fun shutdown() {
        executor.shutdownNow()
    }
}
