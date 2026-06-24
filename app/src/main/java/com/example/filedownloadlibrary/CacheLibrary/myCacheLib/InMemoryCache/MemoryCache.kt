package com.example.filedownloadlibrary.CacheLibrary.myCacheLib.InMemoryCache

import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.DiskCache.db.CacheItemEntity
import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.EvictionPolicy

class MemoryCache() {

    private var maxSize = 0
    private var currentSize = 0
    private var hashMap = HashMap<String, CacheItemEntity>()

    private var evictionPolicy : EvictionPolicy = EvictionPolicy.LRU

    fun init(maxSize : Int,evictionPolicy: EvictionPolicy) {
        this.maxSize = maxSize
        this.evictionPolicy = evictionPolicy
    }

    fun put(key : String, item : CacheItemEntity) {
        synchronized(this) {
            // Subtract old item size if replacing
            val existing = hashMap[key]
            if (existing != null) {
                currentSize -= existing.sizeBytes
            }
            if(currentSize + item.value.size > maxSize) evict(currentSize + item.value.size)
            val cacheItemEntity = CacheItemEntity(
                id = key,
                value = item.value,
                sizeBytes = item.value.size,
                accessCount = 1,
            )
            hashMap.put(key, cacheItemEntity)
            currentSize = currentSize + item.value.size
        }
    }

    fun remove(key: String) {
        synchronized(this) {
            val removed = hashMap.remove(key)
            if (removed != null) currentSize -= removed.sizeBytes
        }
    }

    fun clear() {
        synchronized(this) {
            hashMap.clear()
            currentSize = 0
        }
    }

    fun get(key : String): CacheItemEntity? {
        synchronized(this) {
            val cachedItem = hashMap.get(key)
            val newItem = cachedItem?.copy(
                accessCount = cachedItem.accessCount + 1,
                lastModifiedTime = System.currentTimeMillis()
            ) ?: return null

            hashMap.put(key, newItem)
            return newItem
        }
    }

    fun evict(size : Int){
        if(size >= maxSize){
            when(evictionPolicy){
                EvictionPolicy.LRU -> evictWithLRU(size)
                EvictionPolicy.LFU -> evictWithLFU(size)

            }
        }
    }

    fun evictWithLRU(size : Int){
        var currentSize = size
        val entries = hashMap.values.toList().sortedBy { it.lastModifiedTime }
        for(item in entries){
            if(currentSize < maxSize) break
            hashMap.remove(item.id)
            currentSize -= item.sizeBytes
        }
        this.currentSize = currentSize
    }

    fun evictWithLFU(size : Int){
        var currentSize = size
        val entries = hashMap.values.toList().sortedBy { it.accessCount }
        for(item in entries){
            if(currentSize < maxSize) break
            hashMap.remove(item.id)
            currentSize -= item.sizeBytes
        }
        this.currentSize = currentSize
    }


}