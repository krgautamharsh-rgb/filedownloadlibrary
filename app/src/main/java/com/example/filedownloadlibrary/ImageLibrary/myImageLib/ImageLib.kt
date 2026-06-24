package com.example.filedownloadlibrary.ImageLibrary.myImageLib

import android.content.Context
import com.example.filedownloadlibrary.ImageLibrary.myImageLib.loader.ImageLoader

object ImageLib {

    var requestManager : RequestManager ?= null


    fun init(context: Context){
        synchronized(this){
            val imageLoader = ImageLoader(context)
            val imageCache = ImageCache(context,100*1024*1024)
            requestManager = RequestManager(imageLoader,imageCache)
        }
    }


    fun with(context: Context) : ImageRequest{
        val manager = requestManager ?: run {
            init(context)
            requestManager!!
        }
        return ImageRequest(manager)
    }

}

