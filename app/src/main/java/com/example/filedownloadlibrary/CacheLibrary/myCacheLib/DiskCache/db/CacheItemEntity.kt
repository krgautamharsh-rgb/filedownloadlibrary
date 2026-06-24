package com.example.filedownloadlibrary.CacheLibrary.myCacheLib.DiskCache.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("cache_table")
data class CacheItemEntity(
    @PrimaryKey
    val id : String ,
    val value : ByteArray,
    val sizeBytes : Int,
    val accessCount : Int = 1,
    val lastModifiedTime : Long = System.currentTimeMillis()
)
