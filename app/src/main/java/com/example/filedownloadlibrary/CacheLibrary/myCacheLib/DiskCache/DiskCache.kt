package com.example.filedownloadlibrary.CacheLibrary.myCacheLib.DiskCache

import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.DiskCache.db.CacheDao_
import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.DiskCache.db.CacheItemEntity
import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.EvictionPolicy

class DiskCache {

    private var maxSize = 0
    private var evictionPolicy = EvictionPolicy.LRU
    lateinit var cacheDao : CacheDao_

    fun init(maxSize : Int , evictionPolicy: EvictionPolicy, cacheDao_: CacheDao_){
        this.maxSize = maxSize
        this.evictionPolicy = evictionPolicy
        this.cacheDao = cacheDao_
    }


    fun get(key : String) : CacheItemEntity?{
        synchronized(this) {
            val item = cacheDao?.get(key) ?: return null
            val newItem = item.copy(
                accessCount = item.accessCount + 1,
                lastModifiedTime = System.currentTimeMillis()
            )
            cacheDao.put(newItem)
            return newItem
        }
    }

    fun put(cacheItem : CacheItemEntity) {
        synchronized(this) {
            val size = cacheDao.totalSize()
            if (size + cacheItem.value.size > maxSize) {
                evict(size + cacheItem.value.size)
            }
            cacheDao.put(cacheItem)
        }
    }

    fun evict(size : Long){
        if(size >= maxSize){
            when(evictionPolicy){
                EvictionPolicy.LRU -> evictWithLRU(size)
                EvictionPolicy.LFU -> evictWithLFU(size)

            }
        }
    }

    fun evictWithLRU(size : Long){
        var currentSize = size
        val entries = cacheDao.entriesByLRU()
        val keysToRemove = mutableListOf<String>()
        for(item in entries){
            if(currentSize < maxSize) break
            keysToRemove.add(item.id)
            currentSize -= item.sizeBytes
        }
        if (keysToRemove.isNotEmpty()) cacheDao.removeKeys(keysToRemove)
    }

    fun evictWithLFU(size : Long){
        var currentSize = size
        val entries = cacheDao.entriesByLFU()
        val keysToRemove = mutableListOf<String>()
        for(item in entries){
            if(currentSize < maxSize) break
            keysToRemove.add(item.id)
            currentSize -= item.sizeBytes
        }
        if (keysToRemove.isNotEmpty()) cacheDao.removeKeys(keysToRemove)
    }
}