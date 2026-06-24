package com.example.filedownloadlibrary.FileDownloader.myFileDownloaderLib

import android.os.Handler
import android.os.Looper
import okhttp3.OkHttpClient
import okhttp3.Request

class DownloadWorker(
    private val task: FileDownloadTask,
    private val httpClient: OkHttpClient,
    private val fileStore : FileStore
) : Runnable {

    private val mainHandler = Handler(Looper.getMainLooper())

    override fun run() {
        try {
            val request = Request.Builder()
                .url(task.downloadRequest.url)
                .build()

            task.start()
            val response = httpClient.newCall(request).execute()

            if (!response.isSuccessful) {
                response.close()
                task.jobState = JobState.FAILED
                notifyOnMain { it.onFailed() }
                return
            }

            val body = response.body
            if (body == null) {
                response.close()
                task.jobState = JobState.FAILED
                notifyOnMain { it.onFailed() }
                return
            }

            val inputStream = body.byteStream()
            val outputStream = fileStore.getFile(task.downloadRequest.destinationPath)

            try {
                val bucket = ByteArray(8192)
                var bytesRead: Int

                while (inputStream.read(bucket).also { bytesRead = it } != -1) {

                    if (task.jobState == JobState.PAUSED) {
                        notifyOnMain { it.onPaused() }
                        while (task.jobState == JobState.PAUSED) {
                            Thread.sleep(500)
                        }
                    }

                    if (task.jobState == JobState.CANCELLED) {
                        outputStream.close()
                        inputStream.close()
                        response.close()
                        fileStore.failAndCleanup(task.downloadRequest.destinationPath)
                        notifyOnMain { it.onCancelled() }
                        return
                    }

                    outputStream.write(bucket, 0, bytesRead)
                }

                outputStream.close()
                inputStream.close()
                response.close()

                task.jobState = JobState.COMPLETED
                notifyOnMain { it.onSuccess() }

            } catch (e: Exception) {
                outputStream.close()
                inputStream.close()
                response.close()
                fileStore.failAndCleanup(task.downloadRequest.destinationPath)
                task.jobState = JobState.FAILED
                notifyOnMain { it.onFailed() }
            }

        } catch (e: Exception) {
            fileStore.failAndCleanup(task.downloadRequest.destinationPath)
            task.jobState = JobState.FAILED
            notifyOnMain { it.onFailed() }
        }
    }

    private fun notifyOnMain(action: (FileDownloadCallback) -> Unit) {
        mainHandler.post {
            task.callbacks.forEach { action(it) }
        }
    }
}