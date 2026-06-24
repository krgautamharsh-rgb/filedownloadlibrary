//package com.example.filedownloadlibrary.CacheLibrary
//
//import android.content.Context
//import androidx.room.Dao
//import androidx.room.Database
//import androidx.room.Entity
//import androidx.room.Insert
//import androidx.room.OnConflictStrategy
//import androidx.room.PrimaryKey
//import androidx.room.Query
//import androidx.room.Room
//import androidx.room.RoomDatabase
//import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.CacheManager
//import dagger.Module
//import dagger.Provides
//import dagger.hilt.InstallIn
//import dagger.hilt.android.qualifiers.ApplicationContext
//import dagger.hilt.components.SingletonComponent
//import java.util.concurrent.ConcurrentHashMap
//import javax.inject.Inject
//import javax.inject.Singleton
//import kotlinx.coroutines.sync.Mutex
//import kotlinx.coroutines.sync.withLock
//
//
//
//@Singleton
//class Cache_ @Inject constructor(private val cacheManager: CacheManager){
//
//    private val mutex = Mutex()
//
//    fun init(memorySize : Int, diskSize : Int, evictionStrategy: EvictionStrategy){
//        cacheManager.init(memorySize,diskSize,evictionStrategy)
//    }
//
//    // check in memory cache , if not check in disk cache if present bring in memory cache do eviction if needed in memory cache
//    suspend fun get(key : String) : ByteArray? = mutex.withLock {
//        cacheManager.get(key)
//    }
//
//    // put in disk cache and in memory cache , do eviction in both if needed
//    suspend fun set(key : String , value : ByteArray ) = mutex.withLock {
//        cacheManager.set(key, value)
//    }
//}
//
//enum class EvictionStrategy { LFU, LRU }
//
//
//interface CacheEviction {
//
//    suspend fun evict(cacheItem: CacheItem)
//
//}
//
//class MemoryCache : CacheEviction {
//
//     val memoryCache = ConcurrentHashMap<String, CacheItem>()
//
//    var maxSize : Int = 0
//
//    lateinit var evictionStrategy : EvictionStrategy
//
//    fun init(memorySize: Int,evictionStrategy: EvictionStrategy) {
//        maxSize = memorySize
//        this.evictionStrategy = evictionStrategy
//    }
//
//    suspend fun put(key : String , value : CacheItem) {
//        evict(value)
//        memoryCache.put(key, value)
//    }
//
//    fun get(key : String) : CacheItem? {
//        val item = memoryCache.get(key)
//        item ?: return null
//        val newItem = item.copy(
//            accessCount = item.accessCount + 1,
//            lastModifiedTime = System.currentTimeMillis()
//        )
//        memoryCache.put(key, newItem)
//        return newItem
//    }
//
//    override suspend fun evict(cacheItem: CacheItem) {
//        while(memoryCache.values.sumOf { it.value.size } + cacheItem.value.size > maxSize){
//            if(evictionStrategy == EvictionStrategy.LRU) {
//                val key = memoryCache.minByOrNull { it.value.lastModifiedTime }?.key ?: break
//                memoryCache.remove(key)
//            }
//            else if (evictionStrategy == EvictionStrategy.LFU){
//                val key = memoryCache.minByOrNull { it.value.accessCount }?.key ?: break
//                memoryCache.remove(key)
//            }
//            else break
//        }
//    }
//
//}
//
//@Singleton
//class CacheManager @Inject constructor(
//    private val cacheDao: CacheDao
//)  {
//
//    lateinit var memoryCache : MemoryCache
//
//    lateinit var diskCache: DiskCache
//
//    fun init(memorySize : Int, diskSize : Int,evictionStrategy: EvictionStrategy){
//        memoryCache = MemoryCache()
//        memoryCache.init(memorySize,evictionStrategy)
//        diskCache = DiskCache()
//        diskCache.init(diskSize,cacheDao,evictionStrategy)
//    }
//
//    // check in memory cache , if not check in disk cache if present bring in memory cache do eviction if needed in memory cache
//    suspend fun get(key : String) : ByteArray? {
//        val memoryCacheValue = memoryCache.get(key)
//        if(memoryCacheValue == null) {
//            val disCacheValue = diskCache.get(key)
//            if(disCacheValue != null){
//                memoryCache.put(key,disCacheValue)
//                return disCacheValue.value
//            }
//        }
//        return memoryCacheValue?.value
//    }
//
//    // put in disk cache and in memory cache , do eviction in both if needed
//    suspend fun set(key : String , value : ByteArray ) {
//        val cacheItem = CacheItem(
//            id = key,
//            value = value,
//            lastModifiedTime = System.currentTimeMillis(),
//            accessCount = 1
//        )
//        memoryCache.put(key,cacheItem)
//        diskCache.put(cacheItem)
//    }
//}
//
//class DiskCache : CacheEviction{
//
//     var maxDiskSize : Int = 0
//
//    lateinit var cacheDao: CacheDao
//
//    lateinit var evictionStrategy : EvictionStrategy
//
//    fun init(diskSize : Int,dao : CacheDao,evictionStrategy: EvictionStrategy){
//        maxDiskSize = diskSize
//        cacheDao = dao
//        this.evictionStrategy = evictionStrategy
//    }
//
//    suspend fun put(cacheItem: CacheItem){
//        evict(cacheItem)
//        cacheDao.insert(cacheItem)
//    }
//
//    suspend fun get(key : String) : CacheItem?{
//        val item = cacheDao.getItem(key)
//        item ?: return null
//        val newItem = item.copy(
//            accessCount = item.accessCount + 1,
//            lastModifiedTime = System.currentTimeMillis()
//        )
//        cacheDao.insert(newItem)
//        return newItem
//    }
//
//
//    override suspend fun evict(cacheItem: CacheItem) {
//        while(cacheDao.getDiskCacheSize() + cacheItem.value.size > maxDiskSize){
//            if(evictionStrategy == EvictionStrategy.LRU) {
//                cacheDao.deleteLeatRecentlyUsedITem()
//            }
//            else if(evictionStrategy == EvictionStrategy.LFU){
//                cacheDao.deleteLeastFrequentlyUsedITem()
//            }
//            else break
//        }
//    }
//
//
//}
//
//@Entity
//data class CacheItem (
//    @PrimaryKey val id : String,
//    val value : ByteArray,
//    val lastModifiedTime : Long,
//    val accessCount : Int
//)
//
//
//@Database(entities = [CacheItem::class], version = 1, exportSchema = false)
//abstract class CacheDatabase : RoomDatabase() {
//
//    abstract fun cacheDao() : CacheDao
//
//}
//
//
//@Dao
//interface CacheDao {
//
//    @Insert(onConflict = OnConflictStrategy.REPLACE)
//    suspend fun insert(cacheItem: CacheItem)
//
//    @Query("SELECT * FROM CacheItem WHERE id = :key")
//    suspend fun getItem(key : String) : CacheItem?
//
//    @Query("SELECT SUM(LENGTH(value)) FROM CacheItem")
//    suspend fun getDiskCacheSize() : Int
//
//    @Query("DELETE FROM CacheItem WHERE id IN (SELECT id FROM CacheItem ORDER BY lastModifiedTime ASC LIMIT 1)")
//    suspend fun deleteLeatRecentlyUsedITem()
//
//    @Query("DELETE FROM CacheItem WHERE id IN (SELECT id FROM CacheItem ORDER BY accessCount ASC LIMIT 1)")
//    suspend fun deleteLeastFrequentlyUsedITem()
//
//}
//
//
//@Module
//@InstallIn(SingletonComponent::class)
//class CoreModule {
//
//    @Provides
//    @Singleton
//    fun provideRoomDatabase(@ApplicationContext context: Context): CacheDatabase {
//        return Room.databaseBuilder(context, CacheDatabase::class.java,"cache_db").build()
//    }
//
//    @Provides
//    @Singleton
//    fun provideCacheDao(db : CacheDatabase) = db.cacheDao()
//}