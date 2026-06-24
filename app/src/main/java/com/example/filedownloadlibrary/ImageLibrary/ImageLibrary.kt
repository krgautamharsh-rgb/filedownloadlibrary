//package com.example.filedownloadlibrary.ImageLibrary
//
//import android.net.Uri
//import android.util.LruCache
//import okhttp3.OkHttpClient
//import okhttp3.Request
//import java.io.File
//import java.util.concurrent.Executors
//import java.util.concurrent.TimeUnit
//import javax.inject.Singleton
//
//enum class STATE { STARTED,PAUSED, STOP,CANCELLED }
//
//class ImageLoadTask(val imageRequest: ImageRequest) {
//
//    val observers = mutableListOf<ImageLoadCallback>()
//    var jobSTATE = STATE.STARTED
//
//    fun pause() {
//        jobSTATE = STATE.PAUSED
//    }
//
//    fun stop() {
//        jobSTATE = STATE.STOP
//    }
//
//    fun cancel() {
//        jobSTATE = STATE.CANCELLED
//    }
//
//    fun addObservers(callback: ImageLoadCallback) = observers.add(callback)
//}
//
//interface ImageLoadCallback {
//    fun onSuccess(data : ByteArray)
//    fun onFailed(error : String)
//}
//
//sealed class ImageRequest(width: Int, height: Int) {
//     class NetworkImageRequest(
//        val url: String,
//        val width: Int,
//        val height: Int,
//    ) : ImageRequest(width, height)
//
//     class DiskImageRequest(
//        val path: Uri,
//        val width: Int,
//        val height: Int,
//    ) : ImageRequest(width, height)
//}
//
//
//@Singleton
//class ImageDownloader {
//
//    val exectuors = Executors.newFixedThreadPool(10)
//    val imageDispatcher = ImageDispatcher()
//    fun loadImage(request: ImageRequest) : ImageLoadTask {
//        val task = ImageLoadTask(request)
//        exectuors.submit {
//            imageDispatcher.dispatch(task)
//        }
//        return task
//    }
//}
//
//class ImageDispatcher {
//
//    val cache = Cache()
//    val imageSource = NetworkSource()
//    val fileSource = FileSource()
//
//    fun dispatch(task: ImageLoadTask) {
//       val cachedData = cache.find(task.imageRequest)
//        if (cachedData != null) {
//            task.observers.forEach { it.onSuccess(cachedData) }
//        }
//        val imageData = when(val req = task.imageRequest){
//            is ImageRequest.DiskImageRequest -> fileSource.load(task,req)
//            is ImageRequest.NetworkImageRequest -> imageSource.load(task,req)
//        }
//        imageData?.let{cache.put(task.imageRequest,it)}
//    }
//
//}
//
//class Cache {
//    val memoryCache = LruCache<String, ByteArray>(10)
//
//    fun put(request: ImageRequest, data : ByteArray) : ByteArray?{
//        return runCatching { memoryCache.put(getKey(request), data) }.getOrNull()
//    }
//
//    fun find(request: ImageRequest) : ByteArray?{
//        return runCatching { memoryCache.get(getKey(request)) }.getOrNull()
//    }
//
//    fun getKey(request: ImageRequest) : String{
//        when(request){
//            is ImageRequest.DiskImageRequest -> "${request.path}_${request.width}_${request.height}"
//            is ImageRequest.NetworkImageRequest -> "${request.url}_${request.width}_${request.height}"
//        }
//    }
//}
//
//class NetworkSource {
//    val okHttpClient = OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS)
//        .readTimeout(15, TimeUnit.SECONDS).build()
//
//     fun load(task : ImageLoadTask,request: ImageRequest.NetworkImageRequest) : ByteArray? {
//        val request = Request.Builder().url(request.url).build()
//        val response = okHttpClient.newCall(request).execute()
//        val body = response.body ?: throw Exception("body is null")
//        if(!response.isSuccessful) {
//            task.observers.forEach {
//                it.onFailed("api failed")
//            }
//            return null
//        }
//        val inputStream = body.byteStream()
//        var bytesRead : Int
//       val bucket = ByteArray(8192)
//       val final = ByteArray(body.bytes().size)
//        while(inputStream.read(bucket).also { bytesRead = it } != -1){
//            while(task.jobSTATE == STATE.PAUSED) Thread.sleep(500)
//            if(task.jobSTATE == STATE.CANCELLED) return null
//            final.add(bucket,0,bytesRead)
//        }
//
//         task.observers.forEach {
//             it.onSuccess(final)
//         }
//        return final
//    }
//
//
//}
//
//
//class FileSource {
//     fun load(task : ImageLoadTask,request: ImageRequest.DiskImageRequest): ByteArray? {
//        val file = File(request.path.toString())
//         if(file.exists()){
//             task.observers.forEach { it.onSuccess(file.readBytes()) }
//             return file.readBytes()
//         }
//         task.observers.forEach { it.onFailed("file not found") }
//         return null
//    }
//
//}