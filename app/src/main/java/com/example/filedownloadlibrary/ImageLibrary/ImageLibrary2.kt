//package com.example.filedownloadlibrary.ImageLibrary
//
//import android.content.Context
//import android.graphics.Bitmap
//import android.graphics.BitmapFactory
//import android.os.Looper
//import android.util.LruCache
//import android.widget.ImageView
//import okhttp3.OkHttpClient
//import okhttp3.Request
//import java.io.File
//import java.io.InputStream
//import java.util.concurrent.Executors
//import java.util.logging.Handler
//
//sealed class ImageRequest {
//
//    abstract val width : Int
//    abstract val height : Int
//    abstract val placeholder : Int?
//
//    data class NetworkRequest(
//        val url : String,
//        override val width : Int,
//        override val height: Int,
//        override val placeholder: Int? = null
//    ) : ImageRequest()
//
//    data class DiskRequest(
//        val path : String,
//        override val width : Int,
//        override val height: Int,
//        override val placeholder: Int? = null
//    ) : ImageRequest()
//
//    fun getKey() : String {
//       return when(this){
//            is DiskRequest -> "${path}_${width}_${height}"
//            is NetworkRequest -> "${url}_${width}_${height}"
//        }
//    }
//}
//
//object BitmapDecoder {
//
//    fun downScale(file : File, width : Int, height : Int) : Bitmap {
//        val options = BitmapFactory.Options().apply {
//            inJustDecodeBounds = true
//            BitmapFactory.decodeFile(file.absolutePath,this)
//
//            inSampleSize = calculateInSampleSize(this,width,height)
//            inJustDecodeBounds = false
//        }
//        return BitmapFactory.decodeFile(file.absolutePath,options)
//    }
//
//    private fun calculateInSampleSize(options : BitmapFactory.Options, reqW : Int, reqH : Int) : Int {
//        val(h,w) = options.outHeight to options.outWidth
//        var isSampleSize = 1
//        if(h > reqH || w > reqW){
//            val halfH = h/2
//            val halfW = w/2
//            while(halfH/isSampleSize >= reqH && halfW/isSampleSize >= reqW){
//                isSampleSize *= 2
//            }
//        }
//        return isSampleSize
//    }
//}
//
//class RequestDispatcher(context: Context) {
//    val loader = ImageLoader(context)
//
//    fun loadUrl(request: ImageRequest ,imageView: ImageView){
//        val key = request.getKey()
//        loader.load(key,imageView)
//    }
//
//class ImageLoader(context: Context) {
//
//    val cache = ImageCache(context)
//    val networkClient = NetworkClient()
//    val executors = Executors.newFixedThreadPool(10)
//    val mainHandler = Handler(Looper.getMainLooper())
//
//
//    fun load(url : String, imageView: ImageView) : Bitmap{
//        val key = url
//        val reqW = imageView.width
//        val reqH = imageView.height
//
//        val cachedBitmap = cache.getFromMemory(key)
//        if(cachedBitmap != null) return cachedBitmap
//
//        executors.execute {
//
//            val cachedFile = cache.getFromDisk(key)
//            if (cachedFile != null) {
//                val bitmap = BitmapDecoder.downScale(cachedFile, reqW, reqH)
//                cache.setInMemory(key, bitmap)
//                imageView.setImageBitmap(bitmap)
//            }
//            else{
//                val inputStream = networkClient.load(url)
//                cache.putInDisk(key,inputStream)
//                val file = cache.getFromDisk(key)
//                if(file != null) {
//                    val bitmap = BitmapDecoder.downScale(file, reqW, reqH)
//                    imageView.setImageBitmap(bitmap)
//                }
//
//            }
//        }
//    }
//
//
//}
//
//class ImageCache(context : Context) {
//
//    private val memoryCache = object : LruCache<String, Bitmap>(
//        (Runtime.getRuntime().maxMemory()/8).toInt()
//    ) {
//        override fun sizeOf(key: String?, value: Bitmap?): Int {
//           val bytes = value?.byteCount ?: return 0
//           return bytes/1024
//        }
//    }
//
//    private val diskCacheDir = File(context.cacheDir,"image_disk_cache",).apply { mkdir() }
//
//    fun getFromMemory(key : String ) : Bitmap {
//        return memoryCache.get(key)
//    }
//
//    fun setInMemory(key : String,value : Bitmap) {
//        memoryCache.put(key,value)
//    }
//
//    fun getFromDisk(key : String) : File?{
//        val file = File(diskCacheDir,key)
//        if(file.exists()) return file
//        return null
//    }
//
//    fun putInDisk(key : String,value : InputStream){
//        val file = File(diskCacheDir, key)
//        file.outputStream().use { value.copyTo(it) }
//    }
//}
//
//class NetworkClient() {
//    val okHttp = OkHttpClient()
//
//    fun load(url : String) : InputStream? {
//        val request = Request.Builder().url(url).build()
//        val response = okHttp.newCall(request).execute()
//        return response.body?.byteStream()
//    }
//}
