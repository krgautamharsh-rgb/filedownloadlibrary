package com.example.filedownloadlibrary.ImageLibrary.myImageLib

import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import androidx.collection.LruCache

class ImageCache(context: Context, maxSize : Int?=null) {

    private val cache : LruCache<ImageKey, Bitmap>

    init {
        val size = maxSize ?: run {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memoryClass = am.memoryClass
           ( memoryClass * 1024 * 1024)/ 8
        }
        cache = object : LruCache<ImageKey, Bitmap>(size) {
            override fun sizeOf(key: ImageKey, value: Bitmap): Int {
                return value.byteCount
            }
        }

    }

    fun get(key : ImageKey) : Bitmap? {
        return cache.get(key)
    }

    fun put(key : ImageKey , value : Bitmap){
        cache.put(key,value)
    }

}