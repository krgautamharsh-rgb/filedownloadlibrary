package com.example.filedownloadlibrary.CacheLibrary.cachelib.eviction

import com.example.filedownloadlibrary.CacheLibrary.cachelib.EvictionPolicy
import com.example.filedownloadlibrary.CacheLibrary.cachelib.journal.CacheDao
import com.example.filedownloadlibrary.CacheLibrary.cachelib.journal.EvictCandidate
import com.example.filedownloadlibrary.CacheLibrary.cachelib.memory.InMemoryCache

/**
 * Manages cache overflow by evicting items from both disk (Room) and memory
 * according to the configured eviction policy.
 *
 * Follows the Single-responsibility principle: CacheDao and InMemoryCache don't
 * know about eviction — this component orchestrates it.
 */
class CacheEvictor(
    private val cacheDao: CacheDao,
    private val memoryCache: InMemoryCache,
    private val policy: EvictionPolicy,
    private val maxDiskSize: Long,
    private val maxMemorySize: Long
) {

    /**
     * Check disk usage and evict items if over the limit.
     * Fetches only key + size (no BLOBs) ordered by policy, then batch-deletes.
     */
    fun evictDiskIfNeeded() {
        val currentSize = cacheDao.totalSize()
        if (currentSize <= maxDiskSize) return

        val bytesToFree = currentSize - maxDiskSize
        val candidates = when (policy) {
            EvictionPolicy.LRU -> cacheDao.entriesByLRU()
            EvictionPolicy.LFU -> cacheDao.entriesByLFU()
            EvictionPolicy.FIFO -> cacheDao.entriesByFIFO()
        }

        val keysToRemove = selectKeysToFree(candidates, bytesToFree)

        // Batch delete from disk
        cacheDao.removeKeys(keysToRemove)

        // Also remove from memory cache to stay consistent
        for (key in keysToRemove) {
            memoryCache.remove(key)
        }
    }

    /**
     * Check in-memory usage and evict from memory only.
     * The disk copy remains — memory is just a fast subset.
     */
    fun evictMemoryIfNeeded() {
        memoryCache.evictToSize(maxMemorySize)
    }

    /**
     * Aggressively clear memory cache (e.g. on system low-memory warning).
     */
    fun onLowMemory() {
        memoryCache.clear()
    }

    /**
     * Trim memory cache to half (e.g. on TRIM_MEMORY_BACKGROUND).
     */
    fun trimMemory() {
        memoryCache.evictToSize(maxMemorySize / 2)
    }

    private fun selectKeysToFree(candidates: List<EvictCandidate>, bytesToFree: Long): List<String> {
        val keys = mutableListOf<String>()
        var freed = 0L
        for (candidate in candidates) {
            if (freed >= bytesToFree) break
            keys.add(candidate.key)
            freed += candidate.size_bytes
        }
        return keys
    }
}
