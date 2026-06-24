package com.example.filedownloadlibrary.CacheLibrary.cachelib.journal

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity — stores both metadata and binary data (BLOB approach).
 * Avoids sync issues between a separate journal and filesystem.
 */
@Entity(tableName = "cache_items")
data class CacheEntry(
    @PrimaryKey
    val key: String,

    @ColumnInfo(typeAffinity = ColumnInfo.BLOB)
    val data: ByteArray,

    @ColumnInfo(name = "size_bytes")
    val sizeBytes: Int,

    @ColumnInfo(name = "access_count")
    val accessCount: Int = 0,

    @ColumnInfo(name = "last_accessed")
    val lastAccessed: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
