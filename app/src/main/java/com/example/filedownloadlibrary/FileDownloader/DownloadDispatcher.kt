package com.example.filedownloadlibrary.FileDownloader

import okhttp3.OkHttpClient
import java.util.concurrent.Executors

class DownloadDispatcher(
    private val maxConcurrentDownloads: Int,
    private val httpClient : OkHttpClient
) {

    val executors = Executors.newFixedThreadPool(maxConcurrentDownloads)
    val fileStore = FileStore()

    fun dispatch(task: FileDownloadTask) {
        val downloaderWorker = DownloadWorker(task,httpClient, fileStore)
        executors.execute( downloaderWorker )
    }

}