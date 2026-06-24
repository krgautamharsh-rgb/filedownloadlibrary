package com.example.filedownloadlibrary.FileDownloader

interface FileDownloadCallback {

    fun onCompleted()
    fun onFailed()
    fun onStopped()
}