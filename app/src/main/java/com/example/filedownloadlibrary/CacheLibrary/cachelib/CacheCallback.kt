package com.example.filedownloadlibrary.CacheLibrary.cachelib

/**
 * Callback interface for async cache operations.
 * Delivers results on the main thread.
 */
interface CacheCallback<T> {
    fun onSuccess(result: T)
    fun onError(error: Exception)
}
