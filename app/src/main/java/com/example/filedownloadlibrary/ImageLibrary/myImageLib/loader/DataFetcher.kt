package com.example.filedownloadlibrary.ImageLibrary.myImageLib.loader

import android.net.Uri
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

interface DataSource {

    fun fetch(source : Uri) : ByteArray
}

class NetworkSource(private val okHttpClient: OkHttpClient) : DataSource{

    override fun fetch(source: Uri): ByteArray {
       val request = Request.Builder().url(source.toString()).build()
       val response = okHttpClient.newCall(request).execute()

       if(!response.isSuccessful) throw Exception("failed response")

       return response.body?.bytes() ?: throw Exception("response body is null")
    }

    companion object{
        fun createClient(cachePath: File, maxSize: Long): OkHttpClient {
            val cache = Cache(File(cachePath, "image_okhttp_cache"), maxSize)
            return OkHttpClient.Builder().cache(cache).connectTimeout(15, TimeUnit.MINUTES)
                .readTimeout(15, TimeUnit.MINUTES).build()
        }
    }

}

class FileSource : DataSource{
    override fun fetch(source: Uri): ByteArray {
        val path = source.path ?: throw Exception("path is null")
        val file = File(path)
        if(!file.exists()){
            throw Exception("file not found !")
        }
        return file.readBytes()
    }

}
