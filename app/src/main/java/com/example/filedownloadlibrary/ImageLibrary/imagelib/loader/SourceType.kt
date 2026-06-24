package com.example.filedownloadlibrary.ImageLibrary.imagelib.loader

import android.net.Uri

/**
 * Identifies the source type from a URI.
 */
enum class SourceType {
    NETWORK,
    FILE,
    RESOURCE,
    CONTENT
}

fun Uri.toSourceType(): SourceType {
    return when (scheme) {
        "http", "https" -> SourceType.NETWORK
        "file" -> SourceType.FILE
        "android.resource" -> SourceType.RESOURCE
        "content" -> SourceType.CONTENT
        else -> throw IllegalArgumentException("Unsupported URI scheme: $scheme")
    }
}
