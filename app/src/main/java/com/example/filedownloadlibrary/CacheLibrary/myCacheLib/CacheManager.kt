package com.example.filedownloadlibrary.CacheLibrary.myCacheLib

import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.DiskCache.DiskCache
import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.DiskCache.db.CacheItemEntity
import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.InMemoryCache.MemoryCache

class CacheManager(
    private val memoryCache: MemoryCache,
    private val diskCache : DiskCache
) {

    @Synchronized
    fun put(key : String, value : ByteArray){
        val item = CacheItemEntity(
            id = key,
            value = value,
            sizeBytes = value.size,
        )
        memoryCache.put(key,item)
        diskCache.put(item)
    }

    @Synchronized
    fun get(key : String) : ByteArray?{
        val memoryCacheValue = memoryCache.get(key)
        if(memoryCacheValue != null) return memoryCacheValue.value

        val diskCacheValue = diskCache.get(key)
        if(diskCacheValue != null) {
            memoryCache.put(key,diskCacheValue)
            return diskCacheValue.value
        }
        return null
    }

    @Synchronized
    fun remove(key: String) {
        memoryCache.remove(key)
        diskCache.cacheDao.remove(key)
    }

    @Synchronized
    fun clearAll() {
        memoryCache.clear()
        diskCache.cacheDao.removeAll()
    }
}