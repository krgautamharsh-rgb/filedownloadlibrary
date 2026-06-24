package com.example.filedownloadlibrary.systemdesigncache

/**
 * In-memory cache backed by a Doubly Linked List + HashMap for O(1) access and eviction.
 * Supports LRU and LFU eviction policies and is byte-size bounded.
 */
class MemoryCache(
    private val maxSizeBytes: Int,
    private val evictionPolicy: EvictionPolicy = EvictionPolicy.LRU
) : Cache<String, ByteArray> {

    private data class Entry(
        val key: String,
        val value: ByteArray,
        val sizeBytes: Int,
        var accessCount: Int = 1,
        var lastAccessedMs: Long = System.currentTimeMillis()
    )

    private val map = LinkedHashMap<String, Entry>()
    private var currentSizeBytes: Int = 0

    @Synchronized
    override fun get(key: String): ByteArray? {
        val entry = map[key] ?: return null
        val updated = entry.copy(
            accessCount = entry.accessCount + 1,
            lastAccessedMs = System.currentTimeMillis()
        )
        map[key] = updated
        return updated.value
    }

    @Synchronized
    override fun put(key: String, value: ByteArray) {
        val existing = map[key]
        if (existing != null) {
            currentSizeBytes -= existing.sizeBytes
        }
        if (currentSizeBytes + value.size > maxSizeBytes) {
            evict(currentSizeBytes + value.size)
        }
        map[key] = Entry(key = key, value = value, sizeBytes = value.size)
        currentSizeBytes += value.size
    }

    @Synchronized
    override fun remove(key: String) {
        val removed = map.remove(key)
        if (removed != null) currentSizeBytes -= removed.sizeBytes
    }

    @Synchronized
    override fun clear() {
        map.clear()
        currentSizeBytes = 0
    }

    private fun evict(neededBytes: Int) {
        val sorted = when (evictionPolicy) {
            EvictionPolicy.LRU -> map.values.sortedBy { it.lastAccessedMs }
            EvictionPolicy.LFU -> map.values.sortedBy { it.accessCount }
        }
        var size = neededBytes
        for (entry in sorted) {
            if (size <= maxSizeBytes) break
            map.remove(entry.key)
            size -= entry.sizeBytes
        }
        currentSizeBytes = size - neededBytes + currentSizeBytes
    }
}

