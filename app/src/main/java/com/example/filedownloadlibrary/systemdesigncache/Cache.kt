package com.example.filedownloadlibrary.systemdesigncache

/**
 * Base cache contract.
 * Per the article, the library caches raw byte data ([ByteArray]) identified by string keys.
 */
interface Cache<K, V> {
    fun get(key: K): V?
    fun put(key: K, value: V)
    fun remove(key: K)
    fun clear()
}

