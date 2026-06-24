package com.example.filedownloadlibrary.ImageLibrary.myImageLib.loader

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.example.filedownloadlibrary.ImageLibrary.myImageLib.ImageKey

class ImageLoader(context: Context) {
    private val fileSource = FileSource()
    private val networkSource = NetworkSource(NetworkSource.createClient(context.cacheDir,250L*1024*1024))
    private val imageDecoder = ImageDecoder()


    fun loadImage(imageKey : ImageKey) : Bitmap{
        val sourceType = imageKey.uri.toSourceType()
        val source = when(sourceType){
            SOURCE.NETWORK -> networkSource
            SOURCE.FILE -> fileSource
        }
        val byteArray = source.fetch(imageKey.uri)
        val scaleDownBitmap = imageDecoder.decode(byteArray,imageKey)
        return scaleDownBitmap
    }

}


enum class SOURCE {
    NETWORK, FILE
}


fun Uri.toSourceType() : SOURCE {
    return when(this.scheme){
        "http","https" -> SOURCE.NETWORK
        "file" -> SOURCE.FILE
        else -> throw Exception("invalid scheme")
    }
}
