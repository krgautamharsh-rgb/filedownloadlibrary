package com.example.filedownloadlibrary.ImageLibrary.myImageLib

import android.net.Uri
import android.widget.ImageView
import androidx.core.net.toUri
import com.example.filedownloadlibrary.ImageLibrary.myImageLib.target.CallbackTarget
import com.example.filedownloadlibrary.ImageLibrary.myImageLib.target.ImageTarget
import com.example.filedownloadlibrary.ImageLibrary.myImageLib.target.ImageViewTarget

class ImageRequest(private val requestManager: RequestManager) {

     var uri: Uri?= null
     var width : Int = 0
     var height : Int = 0

     var imageTarget : ImageTarget? = null

    fun load(url : String) : ImageRequest{
        uri = url.toUri()
        return this
    }

    fun load(uri : Uri) : ImageRequest {
        this.uri = uri
        return this
    }

    fun setHeightWidth(height: Int, width : Int) : ImageRequest{
        this.width = width
        this.height = height
        return this
    }

    fun into(imageView: ImageView){
        val imageViewRequest = ImageViewTarget(imageView)
        this.imageTarget = imageViewRequest
        requestManager.load(this)

    }

    fun into(callback : ImageTarget){
        this.imageTarget = callback
        requestManager.load(this)
    }

    fun getKey() : ImageKey {
        val source = uri ?: throw Exception("uri is null !!")
        return ImageKey(
            uri = source,
            width = this.width,
            height = this.height
        )
    }


}

data class ImageKey (
    val uri : Uri,
    val width : Int,
    val height : Int
)