//package com.example.filedownloadlibrary.CacheLibrary
//
//import android.content.Context
//import android.os.Handler
//import android.os.Looper
//import androidx.room.Dao
//import androidx.room.Database
//import androidx.room.Entity
//import androidx.room.Insert
//import androidx.room.OnConflictStrategy
//import androidx.room.PrimaryKey
//import androidx.room.Query
//import androidx.room.Room
//import androidx.room.RoomDatabase
//import dagger.Module
//import dagger.Provides
//import dagger.hilt.InstallIn
//import dagger.hilt.android.qualifiers.ApplicationContext
//import dagger.hilt.components.SingletonComponent
//import java.util.concurrent.Executors
//import javax.inject.Inject
//import javax.inject.Singleton
//
//// ─── Callback Interface ───────────────────────────────────────────────────────
//
//interface CacheCallback<T> {
//    fun onSuccess(result: T)
//    fun onError(error: Exception)
//}
//
//// ─── Eviction Strategy ────────────────────────────────────────────────────────
//
//enum class CbEvictionStrategy { LFU, LRU }
//
//// ─── Room Entity ──────────────────────────────────────────────────────────────
//
//@Entity(tableName = "CbCacheItem")
//data class CbCacheItem(
//    @PrimaryKey val id: String,
//    val value: ByteArray,
//    val accessCount: Int = 0,
//    val lastModifiedTime: Long = System.currentTimeMillis()
//)
//
//// ─── Room DAO (non-suspend — blocking) ───────────────────────────────────────
//
//@Dao
//interface CbCacheDao {
//    @Insert(onConflict = OnConflictStrategy.REPLACE)
//    fun insert(cacheItem: CbCacheItem)
//
//    @Query("SELECT * FROM CbCacheItem WHERE id = :key")
//    fun getItem(key: String): CbCacheItem?
//
//    @Query("SELECT SUM(LENGTH(value)) FROM CbCacheItem")
//    fun getDiskCacheSize(): Int
//
//    @Query("DELETE FROM CbCacheItem WHERE id IN (SELECT id FROM CbCacheItem ORDER BY lastModifiedTime ASC LIMIT 1)")
//    fun deleteLeastRecentlyUsedItem()
//
//    @Query("DELETE FROM CbCacheItem WHERE id IN (SELECT id FROM CbCacheItem ORDER BY accessCount ASC LIMIT 1)")
//    fun deleteLeastFrequentlyUsedItem()
//}
//
//// ─── Room Database ────────────────────────────────────────────────────────────
//
//@Database(entities = [CbCacheItem::class], version = 1, exportSchema = false)
//abstract class CbCacheDatabase : RoomDatabase() {
//    abstract fun cacheDao(): CbCacheDao
//}
//
//// ─── Eviction Interface ───────────────────────────────────────────────────────
//
//interface CbCacheEviction {
//    fun evict()
//}
//
//// ─── Memory Cache ─────────────────────────────────────────────────────────────
//
//class CbMemoryCache : CbCacheEviction {
//
//    private val memoryCache = HashMap<String, CbCacheItem>()
//    private var maxSize: Int = 0
//    private lateinit var evictionStrategy: CbEvictionStrategy
//
//    fun init(memorySize: Int, evictionStrategy: CbEvictionStrategy) {
//        maxSize = memorySize
//        this.evictionStrategy = evictionStrategy
//    }
//
//    fun put(key: String, value: CbCacheItem) {
//        memoryCache[key] = value
//        evict()
//    }
//
//    fun get(key: String): CbCacheItem? {
//        val item = memoryCache[key] ?: return null
//        val newItem = item.copy(
//            accessCount = item.accessCount + 1,
//            lastModifiedTime = System.currentTimeMillis()
//        )
//        memoryCache[key] = newItem
//        return newItem
//    }
//
//    override fun evict() {
//        while (memoryCache.values.sumOf { it.value.size } > maxSize) {
//            val key = when (evictionStrategy) {
//                CbEvictionStrategy.LRU -> memoryCache.minByOrNull { it.value.lastModifiedTime }?.key
//                CbEvictionStrategy.LFU -> memoryCache.minByOrNull { it.value.accessCount }?.key
//            } ?: break
//            memoryCache.remove(key)
//        }
//    }
//}
//
//// ─── Disk Cache ───────────────────────────────────────────────────────────────
//
//class CbDiskCache : CbCacheEviction {
//
//    private lateinit var cacheDao: CbCacheDao
//    private var maxSize: Int = 0
//    private lateinit var evictionStrategy: CbEvictionStrategy
//
//    fun init(diskSize: Int, evictionStrategy: CbEvictionStrategy, cacheDao: CbCacheDao) {
//        maxSize = diskSize
//        this.evictionStrategy = evictionStrategy
//        this.cacheDao = cacheDao
//    }
//
//    fun put(cacheItem: CbCacheItem) {
//        cacheDao.insert(cacheItem)
//        evict()
//    }
//
//    fun get(key: String): CbCacheItem? {
//        val item = cacheDao.getItem(key) ?: return null
//        val newItem = item.copy(
//            accessCount = item.accessCount + 1,
//            lastModifiedTime = System.currentTimeMillis()
//        )
//        cacheDao.insert(newItem)
//        return newItem
//    }
//
//    override fun evict() {
//        while (cacheDao.getDiskCacheSize() > maxSize) {
//            when (evictionStrategy) {
//                CbEvictionStrategy.LRU -> cacheDao.deleteLeastRecentlyUsedItem()
//                CbEvictionStrategy.LFU -> cacheDao.deleteLeastFrequentlyUsedItem()
//            }
//            if (cacheDao.getDiskCacheSize() == 0) break
//        }
//    }
//}
//
//// ─── Cache Manager ────────────────────────────────────────────────────────────
//
//@Singleton
//class CbCacheManager @Inject constructor(private val cacheDao: CbCacheDao) {
//
//    private val memoryCache = CbMemoryCache()
//    private val diskCache = CbDiskCache()
//
//    fun init(memorySize: Int, diskSize: Int, evictionStrategy: CbEvictionStrategy) {
//        memoryCache.init(memorySize, evictionStrategy)
//        diskCache.init(diskSize, evictionStrategy, cacheDao)
//    }
//
//    fun get(key: String): ByteArray? {
//        val memoryCacheValue = memoryCache.get(key)
//        if (memoryCacheValue != null) return memoryCacheValue.value
//
//        val diskCacheValue = diskCache.get(key)
//        if (diskCacheValue != null) {
//            memoryCache.put(key, diskCacheValue)
//            return diskCacheValue.value
//        }
//
//        return null
//    }
//
//    fun set(key: String, value: ByteArray) {
//        val cacheItem = CbCacheItem(
//            id = key,
//            value = value,
//            accessCount = 1,
//            lastModifiedTime = System.currentTimeMillis()
//        )
//        diskCache.put(cacheItem)
//        memoryCache.put(key, cacheItem)
//    }
//}
//
//// ─── Public Cache API (callback-based) ───────────────────────────────────────
//
//@Singleton
//class CbCache @Inject constructor(private val cacheManager: CbCacheManager) {
//
//    // Single background thread — serializes all DB operations, no locks needed
//    private val executor = Executors.newFixedThreadPool(4)
//
//    // Delivers all callbacks on the main thread — callers don't need runOnUiThread
//    private val mainHandler = Handler(Looper.getMainLooper())
//
//    fun init(memorySize: Int, diskSize: Int, evictionStrategy: CbEvictionStrategy) {
//        cacheManager.init(memorySize, diskSize, evictionStrategy)
//    }
//
//    fun get(key: String, callback: CacheCallback<ByteArray?>) {
//        executor.execute {
//            try {
//                val result = cacheManager.get(key)
//                mainHandler.post { callback.onSuccess(result) }
//            } catch (e: Exception) {
//                mainHandler.post { callback.onError(e) }
//            }
//        }
//    }
//
//    fun set(key: String, value: ByteArray, callback: CacheCallback<Unit>? = null) {
//        executor.execute {
//            try {
//                cacheManager.set(key, value)
//                mainHandler.post { callback?.onSuccess(Unit) }
//            } catch (e: Exception) {
//                mainHandler.post { callback?.onError(e) }
//            }
//        }
//    }
//}
//
//// ─── Hilt DI Module ───────────────────────────────────────────────────────────
//
//@Module
//@InstallIn(SingletonComponent::class)
//class CbCoreModule {
//
//    @Provides
//    @Singleton
//    fun provideRoomDatabase(@ApplicationContext context: Context): CbCacheDatabase {
//        return Room.databaseBuilder(context, CbCacheDatabase::class.java, "cb_cache_db")
//            .fallbackToDestructiveMigration()
//            .build()
//    }
//
//    @Provides
//    @Singleton
//    fun provideCacheDao(database: CbCacheDatabase): CbCacheDao {
//        return database.cacheDao()
//    }
//}
