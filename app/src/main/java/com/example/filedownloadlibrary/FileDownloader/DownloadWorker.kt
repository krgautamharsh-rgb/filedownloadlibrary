package com.example.filedownloadlibrary.FileDownloader

import okhttp3.OkHttpClient
import okhttp3.Request

class DownloadWorker constructor(
    private val task: FileDownloadTask,
    private val httpClient: OkHttpClient,
    private val fileStore : FileStore
) : Runnable {

    override fun run() {
        task.jobState = JobState.STARTED

        try {
            val request = Request.Builder()
                .url(task.downloadRequest.url)
                .build()

            val response = httpClient.newCall(request).execute()

            if (!response.isSuccessful) throw Exception("HTTP ${response.code}")
            val body = response.body ?: throw Exception("Response body is null")

            val  inputStream = body.byteStream()
            val outputStream = fileStore.init(task.downloadRequest.destinationPath)

            val readBucket = ByteArray(8192)
            var bytesRead : Int

            while (inputStream.read(readBucket).also {  bytesRead = it }  != -1){

                if(task.jobState == JobState.CANCELLED){
                    outputStream.close()
                    fileStore.failAndCleanup(task.downloadRequest.destinationPath) // Delete the partial file
                    task.fileDownloadCallback.forEach { it.onStopped() } // Tell the UI!
                    return // Kill the thread
                }

                while (task.jobState == JobState.PAUSED){
                    Thread.sleep(500)
                    // If the user clicks Cancel while it is paused, break out of the sleep loop
                    // so it can hit the Cancel check at the top of the main while loop!
                    if (task.jobState == JobState.CANCELLED) {
                        break
                    }
                }
                outputStream.write(readBucket,0,bytesRead)
            }

            outputStream.close()
            inputStream.close()

            task.jobState = JobState.COMPLETED
            task.fileDownloadCallback.forEach { it.onCompleted() }


        } catch (e: Exception) {
            task.jobState = JobState.FAILED
            task.fileDownloadCallback.forEach { it.onFailed() }
        }
    }

}