package com.example.filedownloadlibrary.ImageLibrary.imagelib

import android.net.Uri

/**
 * Cache key that uniquely identifies an image by its source, dimensions, and format.
 */
data class ImageKey constructor(
    val source: Uri,
    val width: Int,
    val height: Int,
    val format: ImageFormat
)
