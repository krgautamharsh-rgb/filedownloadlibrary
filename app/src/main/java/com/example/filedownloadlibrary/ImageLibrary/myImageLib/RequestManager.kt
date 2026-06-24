package com.example.filedownloadlibrary.ImageLibrary.myImageLib

import android.os.Handler
import android.os.Looper
import com.example.filedownloadlibrary.ImageLibrary.myImageLib.loader.ImageLoader
import java.util.concurrent.Executors


class RequestManager(
    private val imageLoader: ImageLoader,
    private val imageCache: ImageCache,
) {

    private val executors = Executors.newFixedThreadPool(2)
    private val mainThread = Handler(Looper.getMainLooper())

    fun load(imageRequest: ImageRequest){
        val key = imageRequest.getKey()

        val bitmap = imageCache.get(key)
        if(bitmap!= null) {
            runOnUiThread {
                imageRequest.imageTarget?.onFinished(bitmap)
            }
            return
        }

        executors.execute {
            try {
                val bitmap  = imageLoader.loadImage(key)
                runOnUiThread {
                    imageRequest.imageTarget?.onFinished(bitmap)
                }
            }catch (e : Exception){
                imageRequest.imageTarget?.onFailed(e.message ?: "unknown")
            }

        }

    }

    fun runOnUiThread(block:()->Unit){
        if(Looper.myLooper() == Looper.getMainLooper()){
            block.invoke()
        }else{
            mainThread.post(block)
        }
    }

}
