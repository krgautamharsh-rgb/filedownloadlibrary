package com.example.filedownloadlibrary.CacheLibrary.myCacheLib.DiskCache.di

import android.content.Context
import androidx.room.Room
import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.DiskCache.db.CacheDB
import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.DiskCache.db.CacheDao_
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class RoomModule {

    @Provides
    @Singleton
    fun providesRoomDatabase(@ApplicationContext context : Context): CacheDB {
      return  Room.databaseBuilder(context, CacheDB::class.java, "cache_database").build()
    }

    @Provides
    @Singleton
    fun providesCacheDao(cacheDatabase: CacheDB) : CacheDao_ {
        return cacheDatabase.cacheDao()
    }

}