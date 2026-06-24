package com.example.filedownloadlibrary.ImageLibrary.imagelib.target

import android.graphics.Bitmap
import android.widget.ImageView
import java.lang.ref.WeakReference

/**
 * ImageTarget backed by an ImageView. Uses a WeakReference to avoid memory leaks.
 * Validates that the view is still attached to the window before delivering results.
 */
class ImageViewTarget(imageView: ImageView) : ImageTarget {

    private val viewRef = WeakReference(imageView)

    override fun onLoadStarted() {
        // Could set a placeholder here
    }

    override fun onImageLoaded(bitmap: Bitmap) {
        val view = viewRef.get() ?: return
        view.setImageBitmap(bitmap)
    }

    override fun onLoadFailed(error: String) {
        // Could set an error drawable here
    }

    override fun isValid(): Boolean {
        val view = viewRef.get() ?: return false
        return view.isAttachedToWindow
    }
}
