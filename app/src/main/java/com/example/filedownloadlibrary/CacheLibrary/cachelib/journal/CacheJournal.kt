package com.example.filedownloadlibrary.CacheLibrary.cachelib.journal

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase

/**
 * Room DAO for cache operations.
 * Stores both metadata and binary data in the same table (BLOB approach).
 */
@Dao
interface CacheDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun put(entry: CacheEntry)

    @Query("SELECT data FROM cache_items WHERE `key` = :key")
    fun get(key: String): ByteArray?

    @Query(
        "UPDATE cache_items SET access_count = access_count + 1, last_accessed = :now WHERE `key` = :key"
    )
    fun updateAccessMetadata(key: String, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM cache_items WHERE `key` = :key")
    fun remove(key: String)

    @Query("DELETE FROM cache_items")
    fun removeAll()

    @Query("SELECT COALESCE(SUM(size_bytes), 0) FROM cache_items")
    fun totalSize(): Long

    // Eviction queries — ordered by policy, only fetches key + size (no BLOBs loaded)
    @Query("SELECT `key`, size_bytes FROM cache_items ORDER BY last_accessed ASC")
    fun entriesByLRU(): List<EvictCandidate>

    @Query("SELECT `key`, size_bytes FROM cache_items ORDER BY access_count ASC")
    fun entriesByLFU(): List<EvictCandidate>

    @Query("SELECT `key`, size_bytes FROM cache_items ORDER BY created_at ASC")
    fun entriesByFIFO(): List<EvictCandidate>

    @Query("DELETE FROM cache_items WHERE `key` IN (:keys)")
    fun removeKeys(keys: List<String>)
}

/**
 * Lightweight projection — avoids loading BLOBs during eviction scans.
 */
data class EvictCandidate(
    val key: String,
    val size_bytes: Int
)

@Database(entities = [CacheEntry::class], version = 1, exportSchema = false)
abstract class CacheDatabase : RoomDatabase() {
    abstract fun cacheDao(): CacheDao
}
