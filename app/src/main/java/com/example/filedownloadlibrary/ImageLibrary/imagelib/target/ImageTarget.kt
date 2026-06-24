package com.example.filedownloadlibrary.ImageLibrary.imagelib.target

import android.graphics.Bitmap

/**
 * Abstraction for an image loading destination.
 */
interface ImageTarget {
    /** Called when loading starts. */
    fun onLoadStarted()

    /** Called when the image is successfully loaded. */
    fun onImageLoaded(bitmap: Bitmap)

    /** Called when loading fails. */
    fun onLoadFailed(error: String)

    /** Whether this target is still valid (e.g. view is attached). */
    fun isValid(): Boolean
}
