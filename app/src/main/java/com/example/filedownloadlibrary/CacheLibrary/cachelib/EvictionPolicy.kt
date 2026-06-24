package com.example.filedownloadlibrary.CacheLibrary.cachelib

/**
 * Supported cache eviction policies.
 */
enum class EvictionPolicy {
    /** Least Recently Used — evicts items that haven't been accessed for the longest time. */
    LRU,

    /** Least Frequently Used — evicts items with the lowest access count. */
    LFU,

    /** First In First Out — evicts the oldest inserted items first. */
    FIFO
}
