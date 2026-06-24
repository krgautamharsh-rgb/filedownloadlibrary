package com.example.filedownloadlibrary.CacheLibrary.cachelib.dispatcher

import android.os.Handler
import android.os.Looper
import com.example.filedownloadlibrary.CacheLibrary.cachelib.CacheCallback
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Coordinates async read/write operations using a fixed thread pool.
 *
 * Each worker performs a cache operation and delivers the result
 * via CacheCallback on the main thread.
 *
 * Pool size is kept small to avoid spawning too many threads —
 * the article notes this as a key trade-off (responsiveness vs resource usage).
 */
class CacheDispatcher(poolSize: Int = 2) {

    private val executor: ExecutorService = Executors.newFixedThreadPool(poolSize)
    private val mainHandler = Handler(Looper.getMainLooper())

    fun <T> execute(callback: CacheCallback<T>?, operation: () -> T) {
        executor.execute {
            try {
                val result = operation()
                callback?.let { cb ->
                    mainHandler.post { cb.onSuccess(result) }
                }
            } catch (e: Exception) {
                callback?.let { cb ->
                    mainHandler.post { cb.onError(e) }
                }
            }
        }
    }

    fun shutdown() {
        executor.shutdownNow()
    }
}
