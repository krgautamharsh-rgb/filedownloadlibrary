package com.example.filedownloadlibrary.systemdesigncache

/**
 * Coordinates reads and writes between the in-memory cache and the persistent disk cache.
 *
 * Read strategy  : check memory first; on a miss promote the disk entry back into memory.
 * Write strategy : write to both caches so subsequent reads are always fast.
 */
class CacheManager(
    private val memoryCache: MemoryCache,
    private val diskCache: DiskCache
) {
    @Synchronized
    fun get(key: String): ByteArray? {
        return memoryCache.get(key)
            ?: diskCache.get(key)?.also { memoryCache.put(key, it) }
    }

    @Synchronized
    fun put(key: String, value: ByteArray) {
        memoryCache.put(key, value)
        diskCache.put(key, value)
    }

    @Synchronized
    fun remove(key: String) {
        memoryCache.remove(key)
        diskCache.remove(key)
    }

    @Synchronized
    fun clear() {
        memoryCache.clear()
        diskCache.clear()
    }
}
