package com.example.filedownloadlibrary.FileDownloader

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object FileDownloader {

    lateinit var downloadDispatcher : DownloadDispatcher

    private val sharedHttpClient by lazy {
        OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }


    fun init(config : FileDownloaderConfig){
        if (::downloadDispatcher.isInitialized) return
        downloadDispatcher = DownloadDispatcher(config.maxConcurrentDownloads,sharedHttpClient)
    }

    fun download(request: FileDownloadRequest) : FileDownloadTask {
        val task = FileDownloadTask(request)
        downloadDispatcher.dispatch(task)
        return task
    }


    fun pauseAll()  {}

    fun cancelAll() {}

}


data class FileDownloaderConfig(
    val maxConcurrentDownloads: Int
)

data class FileDownloadRequest(
    val url: String,
    val destinationPath: String
)


enum class JobState {
    NOT_STARTED,
    STARTED,
    PAUSED,
    CANCELLED,
    FAILED,
    COMPLETED,
    RESUMED
}