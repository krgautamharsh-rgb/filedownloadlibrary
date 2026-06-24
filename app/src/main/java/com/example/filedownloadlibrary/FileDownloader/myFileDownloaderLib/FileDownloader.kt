package com.example.filedownloadlibrary.FileDownloader.myFileDownloaderLib


object FileDownloader {

    private lateinit var downloadDispatcher : DownloadDispatcher

    fun init(config : FileDownloaderConfig){
        if(::downloadDispatcher.isInitialized) return
        downloadDispatcher = DownloadDispatcher(config.maxConcurrentDownloads)
    }

    fun download(request: FileDownloadRequest): FileDownloadTask {
        val task = FileDownloadTask(request)
        downloadDispatcher.dispatch(task)
        return task
    }

}

data class FileDownloaderConfig(
    val maxConcurrentDownloads: Int
)

data class FileDownloadRequest(
    val url: String,
    val destinationPath: String
)


enum class JobState{
    NOT_STARTED,
    STARTED,
    PAUSED,
    CANCELLED,
    FAILED,
    COMPLETED
}

