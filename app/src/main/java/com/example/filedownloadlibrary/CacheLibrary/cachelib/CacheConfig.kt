package com.example.filedownloadlibrary.CacheLibrary.cachelib

/**
 * Configuration for the cache library.
 *
 * @param maxMemoryCacheSize Maximum in-memory cache size in bytes. Default: 10 MB.
 * @param maxDiskCacheSize Maximum disk (SQLite BLOB) cache size in bytes. Default: 100 MB.
 * @param evictionPolicy The eviction policy to use. Default: LRU.
 */
data class CacheConfig(
    val maxMemoryCacheSize: Long = 10L * 1024 * 1024,
    val maxDiskCacheSize: Long = 100L * 1024 * 1024,
    val evictionPolicy: EvictionPolicy = EvictionPolicy.LRU
)
