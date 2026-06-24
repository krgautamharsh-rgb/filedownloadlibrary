package com.example.filedownloadlibrary.FileDownloader.myFileDownloaderLib

class FileDownloadTask( val downloadRequest: FileDownloadRequest) {

    val callbacks = mutableListOf<FileDownloadCallback>()
    @Volatile
    var jobState = JobState.NOT_STARTED

    fun start() {
        jobState = JobState.STARTED
    }

    fun pause(){
        jobState = JobState.PAUSED
    }

    fun cancel(){
        jobState = JobState.CANCELLED
    }

    fun addCallback(callback: FileDownloadCallback){
        callbacks.add(callback)
    }
}
