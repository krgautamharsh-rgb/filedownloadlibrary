package com.example.filedownloadlibrary.CacheLibrary.myCacheLib

interface CacheCallback<T> {

    fun onSuccess(data : T?)

    fun onError(e : Exception)
}