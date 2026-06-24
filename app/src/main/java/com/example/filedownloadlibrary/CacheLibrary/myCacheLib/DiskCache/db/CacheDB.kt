package com.example.filedownloadlibrary.CacheLibrary.myCacheLib.DiskCache.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [CacheItemEntity::class], version = 1)
abstract class CacheDB : RoomDatabase() {

    abstract fun cacheDao(): CacheDao_
}