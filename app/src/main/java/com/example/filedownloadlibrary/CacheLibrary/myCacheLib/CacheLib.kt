package com.example.filedownloadlibrary.CacheLibrary.myCacheLib

import android.os.Looper
import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.DiskCache.DiskCache
import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.DiskCache.db.CacheDao_
import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.InMemoryCache.MemoryCache
import java.util.concurrent.Executors
import javax.inject.Inject
import javax.inject.Singleton

enum class EvictionPolicy { LRU, LFU }

data class CacheConfig(
    val maxMemoryCacheSize : Int = 10*1024*1024,
    val maxDiskCacheSize : Int = 100*1024*1024,
    val evictionPolicy : EvictionPolicy = EvictionPolicy.LRU
)

@Singleton
class CacheLib @Inject constructor(private val dao_: CacheDao_){
    // have instance of CacheManager

    private val executors = Executors.newFixedThreadPool(5)
    private val mainThreadHandler = android.os.Handler(Looper.getMainLooper())
    lateinit var cacheManager : CacheManager

    fun init(cacheLib: CacheConfig){
        if(!::cacheManager.isInitialized) {
            val memoryCacheLib = MemoryCache()
            memoryCacheLib.init(cacheLib.maxMemoryCacheSize, cacheLib.evictionPolicy)
            val diskCacheLib = DiskCache()
            diskCacheLib.init(cacheLib.maxDiskCacheSize, cacheLib.evictionPolicy,dao_)
            cacheManager = CacheManager(memoryCacheLib,diskCacheLib)
        }
    }

    fun put(key: String,value: ByteArray,callback : CacheCallback<String>){
        executors.execute {
            try {
                cacheManager.put(key, value)
                mainThreadHandler.post {
                    callback.onSuccess("data written !!")
                }
            } catch (e: Exception) {
                mainThreadHandler.post {
                    callback.onError(e)
                }
            }
        }
    }

    fun get(key: String,callback : CacheCallback<ByteArray> ){
        executors.execute {
            try {
                val value = cacheManager.get(key)
                mainThreadHandler.post {
                    value?.let {
                        callback.onSuccess(value)
                    } ?: callback.onError(Exception("value not found"))
                }
            } catch (e: Exception) {
                mainThreadHandler.post {
                    callback.onError(e)
                }
            }
        }
    }
    fun remove(key: String, callback: CacheCallback<String>? = null) {
        executors.execute {
            try {
                cacheManager.remove(key)
                mainThreadHandler.post {
                    callback?.onSuccess("removed")
                }
            } catch (e: Exception) {
                mainThreadHandler.post {
                    callback?.onError(e)
                }
            }
        }
    }

    fun clearAll(callback: CacheCallback<String>? = null) {
        executors.execute {
            try {
                cacheManager.clearAll()
                mainThreadHandler.post {
                    callback?.onSuccess("cleared")
                }
            } catch (e: Exception) {
                mainThreadHandler.post {
                    callback?.onError(e)
                }
            }
        }
    }
}
