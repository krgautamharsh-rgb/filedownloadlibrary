package com.example.filedownloadlibrary.ImageLibrary.imagelib.loader

import android.content.Context
import android.graphics.Bitmap
import com.example.filedownloadlibrary.ImageLibrary.imagelib.ImageKey

/**
 * Coordinates image loading: picks the right DataFetcher based on URI scheme,
 * fetches raw bytes, then decodes via ImageDecoder (Strategy pattern).
 */
class ImageLoader(
    context: Context,
    private val decoder: ImageDecoder = DefaultImageDecoder(),
    diskCacheMaxSize: Long = 250L * 1024 * 1024 // 250 MB default
) {

    private val appContext = context.applicationContext

    private val okHttpClient = NetworkFetcher.createClient(context.cacheDir, diskCacheMaxSize)
    private val networkFetcher = NetworkFetcher(okHttpClient)
    private val fileFetcher = FileFetcher()
    private val resourceFetcher = ResourceFetcher()
    private val contentFetcher = ContentFetcher()

    fun load(key: ImageKey): Bitmap {
        val sourceType = key.source.toSourceType()
        val fetcher = when (sourceType) {
            SourceType.NETWORK -> networkFetcher
            SourceType.FILE -> fileFetcher
            SourceType.RESOURCE -> resourceFetcher
            SourceType.CONTENT -> contentFetcher
        }
        val data = fetcher.fetch(appContext, key.source)
        return decoder.decode(data, key)
            ?: throw ImageLoadException("Failed to decode image: ${key.source}")
    }
}
