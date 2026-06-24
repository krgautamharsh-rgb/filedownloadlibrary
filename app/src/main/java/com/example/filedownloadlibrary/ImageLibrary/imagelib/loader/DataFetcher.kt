package com.example.filedownloadlibrary.ImageLibrary.imagelib.loader

import android.content.Context
import android.net.Uri
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.InputStream
import java.util.concurrent.TimeUnit

/**
 * Fetches raw image bytes from different sources.
 * Delegates to source-specific fetchers based on URI scheme.
 */
interface DataFetcher {
    fun fetch(context: Context, source: Uri): ByteArray
}

/**
 * Fetches images over HTTP/HTTPS using OkHttp.
 * Disk caching is handled entirely by OkHttp's built-in Cache which respects
 * Cache-Control, ETag, and If-Modified-Since headers automatically.
 */
class NetworkFetcher(private val client: OkHttpClient) : DataFetcher {

    override fun fetch(context: Context, source: Uri): ByteArray {
        val request = Request.Builder()
            .url(source.toString())
            .build()

        val response = client.newCall(request).execute()
        if (!response.isSuccessful) {
            response.close()
            throw ImageLoadException("HTTP ${response.code}: ${response.message}")
        }
        return response.body?.bytes()
            ?: throw ImageLoadException("Empty response body for: $source")
    }

    companion object {
        fun createClient(cacheDir: File, diskCacheMaxSize: Long): OkHttpClient {
            val cache = Cache(File(cacheDir, "imagelib_http_cache"), diskCacheMaxSize)
            return OkHttpClient.Builder()
                .cache(cache)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()
        }
    }
}

class FileFetcher : DataFetcher {
    override fun fetch(context: Context, source: Uri): ByteArray {
        val path = source.path ?: throw ImageLoadException("Invalid file URI: $source")
        val file = File(path)
        if (!file.exists()) throw ImageLoadException("File not found: $path")
        return file.readBytes()
    }
}

class ResourceFetcher : DataFetcher {
    override fun fetch(context: Context, source: Uri): ByteArray {
        val inputStream: InputStream = context.contentResolver.openInputStream(source)
            ?: throw ImageLoadException("Cannot open resource: $source")
        return inputStream.use { it.readBytes() }
    }
}

class ContentFetcher : DataFetcher {
    override fun fetch(context: Context, source: Uri): ByteArray {
        val inputStream: InputStream = context.contentResolver.openInputStream(source)
            ?: throw ImageLoadException("Cannot open content: $source")
        return inputStream.use { it.readBytes() }
    }
}

class ImageLoadException(message: String, cause: Throwable? = null) :
    Exception(message, cause)
