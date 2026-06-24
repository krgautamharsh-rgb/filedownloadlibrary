package com.example.filedownloadlibrary.ImageLibrary.imagelib.target

import android.graphics.Bitmap

/**
 * A target that delivers the loaded Bitmap via a callback.
 * Useful for non-UI use cases (e.g. saving to file, post-processing).
 */
class CallbackTarget(
    private val onSuccess: (Bitmap) -> Unit,
    private val onError: ((String) -> Unit)? = null
) : ImageTarget {

    override fun onLoadStarted() {}

    override fun onImageLoaded(bitmap: Bitmap) {
        onSuccess(bitmap)
    }

    override fun onLoadFailed(error: String) {
        onError?.invoke(error)
    }

    override fun isValid(): Boolean = true
}
