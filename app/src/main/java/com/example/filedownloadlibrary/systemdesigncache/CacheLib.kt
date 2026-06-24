package com.example.filedownloadlibrary.systemdesigncache

import android.content.Context

/**
 * Main public entry point for the caching library.
 *
 * Usage:
 *   val cache = CacheLib(context)
 *   cache.init(CacheConfig(maxMemoryCacheSize = 10 * 1024 * 1024, evictionPolicy = EvictionPolicy.LRU))
 *
 *   cache.set("key", bytes).addOnCompleteCallback { task ->
 *       if (task.isSuccessful()) { ... }
 *   }
 *
 *   cache.get("key").addOnCompleteCallback { task ->
 *       val data: ByteArray? = task.getCachedData()
 *   }
 */
class CacheLib(private val context: Context) {

    private lateinit var cacheManager: CacheManager

    /**
     * Must be called once before any get/set/clear operations.
     * Safe to call multiple times — subsequent calls are no-ops.
     */
    fun init(config: CacheConfig = CacheConfig()) {
        if (::cacheManager.isInitialized) return
        val memoryCache = MemoryCache(config.maxMemoryCacheSize, config.evictionPolicy)
        val diskCache = DiskCache(context, config.maxDiskCacheSize, config.evictionPolicy)
        cacheManager = CacheManager(memoryCache, diskCache)
    }

    /**
     * Store [value] bytes under [key].
     * Returns a [CacheTask] immediately; attach a callback for completion notification.
     */
    fun set(key: String, value: ByteArray): CacheTask {
        check(::cacheManager.isInitialized) { "CacheLib not initialized. Call init() first." }
        return CacheDispatcher.put(cacheManager, key, value)
    }

    /**
     * Retrieve bytes stored under [key].
     * Memory is checked first; on a miss the disk is consulted and the result is
     * promoted back into memory ("cache warming").
     * Returns a [CacheTask] immediately; attach a callback for the result.
     */
    fun get(key: String): CacheTask {
        check(::cacheManager.isInitialized) { "CacheLib not initialized. Call init() first." }
        return CacheDispatcher.get(cacheManager, key)
    }

    /**
     * Remove the item stored under [key] from both memory and disk.
     * Returns a [CacheTask] immediately.
     */
    fun clear(key: String): CacheTask {
        check(::cacheManager.isInitialized) { "CacheLib not initialized. Call init() first." }
        return CacheDispatcher.remove(cacheManager, key)
    }

    /**
     * Remove every cached item from both memory and disk synchronously.
     * Use when the app needs to wipe the whole cache (e.g. on sign-out).
     */
    fun clearAll() {
        check(::cacheManager.isInitialized) { "CacheLib not initialized. Call init() first." }
        cacheManager.clear()
    }
}
