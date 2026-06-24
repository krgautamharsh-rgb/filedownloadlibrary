package com.example.filedownloadlibrary.systemdesigncache

import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors

/**
 * Represents a single async cache operation (get / put / remove).
 *
 * Per the article the task is returned immediately from every public API call.
 * Callers attach a callback via [addOnCompleteCallback]; it is always invoked on
 * the main thread.
 */
class CacheTask {

    @Volatile private var successful: Boolean = false
    @Volatile private var data: ByteArray? = null
    @Volatile private var errorMessage: String? = null
    @Volatile private var completed: Boolean = false

    private val callbacks = mutableListOf<(CacheTask) -> Unit>()
    private val lock = Any()

    fun isSuccessful(): Boolean = successful
    fun getCachedData(): ByteArray? = data
    fun getErrorMessage(): String? = errorMessage

    /**
     * Registers a callback that fires on the main thread when the task finishes.
     * If the task is already complete the callback is posted immediately.
     */
    fun addOnCompleteCallback(callback: (CacheTask) -> Unit): CacheTask {
        synchronized(lock) {
            if (completed) {
                mainHandler.post { callback(this) }
            } else {
                callbacks.add(callback)
            }
        }
        return this
    }

    internal fun complete(result: ByteArray?) {
        synchronized(lock) {
            successful = true
            data = result
            completed = true
            callbacks.forEach { cb -> mainHandler.post { cb(this) } }
        }
    }

    internal fun fail(message: String) {
        synchronized(lock) {
            successful = false
            errorMessage = message
            completed = true
            callbacks.forEach { cb -> mainHandler.post { cb(this) } }
        }
    }

    companion object {
        private val mainHandler = Handler(Looper.getMainLooper())
    }
}

/**
 * Dispatcher — coordinates async cache operations through a bounded worker pool.
 *
 * Using a fixed pool prevents unbounded thread creation when the client issues
 * many concurrent requests (as described in the article's deep-dive section).
 */
object CacheDispatcher {
    private val executor = Executors.newFixedThreadPool(5)

    fun get(cacheManager: CacheManager, key: String): CacheTask {
        val task = CacheTask()
        executor.execute {
            try {
                val value = cacheManager.get(key)
                if (value != null) task.complete(value)
                else task.fail("Value not found for key: $key")
            } catch (e: Exception) {
                task.fail(e.message ?: "Unknown error")
            }
        }
        return task
    }

    fun put(cacheManager: CacheManager, key: String, value: ByteArray): CacheTask {
        val task = CacheTask()
        executor.execute {
            try {
                cacheManager.put(key, value)
                task.complete(null)
            } catch (e: Exception) {
                task.fail(e.message ?: "Unknown error")
            }
        }
        return task
    }

    fun remove(cacheManager: CacheManager, key: String): CacheTask {
        val task = CacheTask()
        executor.execute {
            try {
                cacheManager.remove(key)
                task.complete(null)
            } catch (e: Exception) {
                task.fail(e.message ?: "Unknown error")
            }
        }
        return task
    }
}

