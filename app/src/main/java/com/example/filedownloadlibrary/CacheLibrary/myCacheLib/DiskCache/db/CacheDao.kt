package com.example.filedownloadlibrary.CacheLibrary.myCacheLib.DiskCache.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CacheDao_ {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun put(cacheItemEntity: CacheItemEntity)

    @Query("SELECT * FROM cache_table WHERE id = :id")
    fun get(id: String): CacheItemEntity?

    @Query("DELETE FROM cache_table WHERE id = :id")
    fun remove(id: String)

    @Query("DELETE FROM cache_table")
    fun removeAll()

    @Query("SELECT COALESCE(SUM(sizeBytes), 0) FROM cache_table")
    fun totalSize(): Long

    @Query("SELECT id, sizeBytes FROM cache_table ORDER BY lastModifiedTime ASC")
    fun entriesByLRU(): List<EvictCandidate>

    @Query("SELECT id, sizeBytes From cache_table ORDER BY accessCount ASC")
    fun entriesByLFU() : List<EvictCandidate>

    @Query("DELETE from cache_table WHERE id IN (:keys)")
    fun removeKeys(keys : List<String>)

}


data class EvictCandidate(
    val id : String,
    val sizeBytes : Int
)