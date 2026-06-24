package com.example.filedownloadlibrary.FileDownloader

class FileDownloadTask(val downloadRequest: FileDownloadRequest){

    val fileDownloadCallback = mutableListOf<FileDownloadCallback>()
    var jobState = JobState.NOT_STARTED

    fun addCallback(callback: FileDownloadCallback){
        fileDownloadCallback.add(callback)
    }

    fun pause() {
        jobState = JobState.PAUSED
    }

    fun resume() {
        jobState = JobState.RESUMED
    }

    fun cancel() {
        jobState = JobState.CANCELLED
    }
}