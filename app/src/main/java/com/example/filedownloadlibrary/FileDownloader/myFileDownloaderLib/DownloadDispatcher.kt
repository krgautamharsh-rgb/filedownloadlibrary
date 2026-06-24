package com.example.filedownloadlibrary.FileDownloader.myFileDownloaderLib

import okhttp3.OkHttpClient
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class DownloadDispatcher(maxConcurrentDownloads: Int) {

    private val executors = Executors.newFixedThreadPool(maxConcurrentDownloads)
    private val fileStore = FileStore()
    private val okHttpClient = OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS).build()

    fun dispatch(task: FileDownloadTask) {
        val downloaderWorker = DownloadWorker(task,okHttpClient, fileStore)
        executors.execute( downloaderWorker )
    }

}