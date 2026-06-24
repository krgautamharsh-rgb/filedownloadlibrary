package com.example.filedownloadlibrary.FileDownloader.myFileDownloaderLib

interface FileDownloadCallback {

    fun onSuccess()

    fun onFailed()

    fun onPaused()

    fun onCancelled()
}