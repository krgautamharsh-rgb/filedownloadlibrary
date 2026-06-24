package com.example.filedownloadlibrary.ImageLibrary.imagelib

import android.graphics.Bitmap
import android.net.Uri
import android.widget.ImageView
import com.example.filedownloadlibrary.ImageLibrary.imagelib.target.CallbackTarget
import com.example.filedownloadlibrary.ImageLibrary.imagelib.target.ImageTarget
import com.example.filedownloadlibrary.ImageLibrary.imagelib.target.ImageViewTarget

/**
 * Fluent builder for an image loading request.
 *
 * Usage:
 *   ImageLib.with(context)
 *       .load("https://example.com/photo.jpg")
 *       .resize(300, 300)
 *       .format(ImageFormat.RGB_565)
 *       .into(imageView)
 */
class ImageRequest internal constructor(private val requestManager: RequestManager) {

    internal var uri: Uri? = null
    internal var width: Int = 0
    internal var height: Int = 0
    internal var format: ImageFormat = ImageFormat.ARGB_8888
    internal var target: ImageTarget? = null

    fun load(source: Uri): ImageRequest {
        this.uri = source
        return this
    }

    fun load(url: String): ImageRequest {
        this.uri = Uri.parse(url)
        return this
    }

    fun resize(width: Int, height: Int): ImageRequest {
        this.width = width
        this.height = height
        return this
    }

    fun format(format: ImageFormat): ImageRequest {
        this.format = format
        return this
    }

    fun into(imageView: ImageView) {
        this.target = ImageViewTarget(imageView)
        // Derive dimensions from the view if not explicitly set
        if (width == 0 && height == 0 && imageView.width > 0 && imageView.height > 0) {
            width = imageView.width
            height = imageView.height
        }
        requestManager.enqueue(this)
    }

    fun into(target: ImageTarget) {
        this.target = target
        requestManager.enqueue(this)
    }

    fun into(onSuccess: (Bitmap) -> Unit, onError: ((String) -> Unit)? = null) {
        this.target = CallbackTarget(onSuccess, onError)
        requestManager.enqueue(this)
    }

    internal fun toKey(): ImageKey {
        val source = uri ?: throw IllegalStateException("Image source URI is not set")
        return ImageKey(source, width, height, format)
    }
}
