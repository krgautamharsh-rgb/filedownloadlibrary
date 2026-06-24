package com.example.filedownloadlibrary.systemdesigncache

enum class EvictionPolicy { LRU, LFU }

data class CacheConfig(
    val maxMemoryCacheSize: Int = 10 * 1024 * 1024,   // 10 MB in bytes
    val maxDiskCacheSize: Long = 100 * 1024 * 1024,   // 100 MB in bytes
    val evictionPolicy: EvictionPolicy = EvictionPolicy.LRU
)

