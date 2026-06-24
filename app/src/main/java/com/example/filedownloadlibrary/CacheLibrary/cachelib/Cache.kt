package com.example.filedownloadlibrary.CacheLibrary.cachelib

import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import androidx.room.Room
import com.example.filedownloadlibrary.CacheLibrary.cachelib.dispatcher.CacheDispatcher
import com.example.filedownloadlibrary.CacheLibrary.cachelib.eviction.CacheEvictor
import com.example.filedownloadlibrary.CacheLibrary.cachelib.journal.CacheDao
import com.example.filedownloadlibrary.CacheLibrary.cachelib.journal.CacheDatabase
import com.example.filedownloadlibrary.CacheLibrary.cachelib.journal.CacheEntry
import com.example.filedownloadlibrary.CacheLibrary.cachelib.memory.InMemoryCache

/**
 * Public API for the Caching Library.
 *
 * Usage:
 *   val cache = Cache.init(context, CacheConfig(
 *       maxMemoryCacheSize = 10 * 1024 * 1024,
 *       maxDiskCacheSize = 100 * 1024 * 1024,
 *       evictionPolicy = EvictionPolicy.LRU
 *   ))
 *
 *   cache.set("avatar", bytes, object : CacheCallback<Unit> {
 *       override fun onSuccess(result: Unit) { /* stored */ }
 *       override fun onError(error: Exception) { /* failed */ }
 *   })
 *
 *   cache.get("avatar", object : CacheCallback<ByteArray?> {
 *       override fun onSuccess(result: ByteArray?) { /* use data */ }
 *       override fun onError(error: Exception) { /* failed */ }
 *   })
 */
class Cache private constructor(
    private val cacheDao: CacheDao,
    private val memoryCache: InMemoryCache,
    private val evictor: CacheEvictor,
    private val dispatcher: CacheDispatcher
) {

    companion object {
        fun init(context: Context, config: CacheConfig = CacheConfig()): Cache {
            val appContext = context.applicationContext

            val db = Room.databaseBuilder(
                appContext,
                CacheDatabase::class.java,
                "cachelib_journal.db"
            ).fallbackToDestructiveMigration().build()

            val cacheDao = db.cacheDao()
            val memoryCache = InMemoryCache(config.maxMemoryCacheSize)
            val evictor = CacheEvictor(
                cacheDao = cacheDao,
                memoryCache = memoryCache,
                policy = config.evictionPolicy,
                maxDiskSize = config.maxDiskCacheSize,
                maxMemorySize = config.maxMemoryCacheSize
            )
            val dispatcher = CacheDispatcher()

            val cache = Cache(cacheDao, memoryCache, evictor, dispatcher)

            // Register low-memory callbacks
            appContext.registerComponentCallbacks(object : ComponentCallbacks2 {
                override fun onConfigurationChanged(newConfig: Configuration) {}

                override fun onLowMemory() {
                    evictor.onLowMemory()
                }

                override fun onTrimMemory(level: Int) {
                    when {
//                        level >= ComponentCallbacks2.TRIM_MEMORY_MODERATE -> evictor.onLowMemory()
                        level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND -> evictor.trimMemory()
                    }
                }
            })

            return cache
        }
    }

    /**
     * Store raw bytes under the given key.
     * Writes to both disk (Room) and memory cache.
     * Triggers eviction if limits are exceeded.
     */
    fun set(key: String, value: ByteArray, callback: CacheCallback<Unit>? = null) {
        dispatcher.execute(callback) {
            val now = System.currentTimeMillis()
            val entry = CacheEntry(
                key = key,
                data = value,
                sizeBytes = value.size,
                accessCount = 1,
                lastAccessed = now,
                createdAt = now
            )
            cacheDao.put(entry)
            memoryCache.put(key, value)
            evictor.evictDiskIfNeeded()
            evictor.evictMemoryIfNeeded()
        }
    }

    /**
     * Retrieve cached data by key.
     * Checks memory first (fast path), falls back to disk (slow path).
     * On disk hit, promotes the item into memory cache.
     */
    fun get(key: String, callback: CacheCallback<ByteArray?>) {
        dispatcher.execute(callback) {
            // Fast path: memory
            val memoryHit = memoryCache.get(key)
            if (memoryHit != null) return@execute memoryHit

            // Slow path: disk
            val diskHit = cacheDao.get(key) ?: return@execute null

            // Update access metadata in Room
            cacheDao.updateAccessMetadata(key)

            // Promote to memory cache
            memoryCache.put(key, diskHit)
            evictor.evictMemoryIfNeeded()

            diskHit
        }
    }

    /**
     * Remove a single item by key from both disk and memory.
     */
    fun clear(key: String, callback: CacheCallback<Unit>? = null) {
        dispatcher.execute(callback) {
            cacheDao.remove(key)
            memoryCache.remove(key)
        }
    }

    /**
     * Remove all cached items.
     */
    fun clearAll() {
        cacheDao.removeAll()
        memoryCache.clear()
    }

    /**
     * Shut down the dispatcher. Call when the cache is no longer needed.
     */
    fun shutdown() {
        dispatcher.shutdown()
    }
}
