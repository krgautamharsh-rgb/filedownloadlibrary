package com.example.filedownloadlibrary.FileDownloader.myFileDownloaderLib

import java.io.File
import java.io.FileOutputStream

class FileStore {

    fun getFile(path : String) : FileOutputStream {
        val file = File(path)
        if(file.exists()) file.delete()
        return FileOutputStream(file)
    }

    fun failAndCleanup(path : String) {
        val file = File(path)
        if(file.exists()) file.delete()
    }
}