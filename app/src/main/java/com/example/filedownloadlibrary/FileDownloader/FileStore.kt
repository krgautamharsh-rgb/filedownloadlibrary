package com.example.filedownloadlibrary.FileDownloader

import java.io.File
import java.io.RandomAccessFile

class FileStore {

    fun init(path : String) : RandomAccessFile {
        val file = File(path)

        // NO RANGE HEADERS SUPPORTED:
        // We cannot resume. If a partial file exists from a previous crash,
        // we MUST delete it so we start with a clean slate at Byte 0.
        if (file.exists()) {
            file.delete()
        }

        // This opens a fresh file, and the blinking cursor naturally starts at Byte 0
        return RandomAccessFile(file,"rw")
    }

    fun checkFileExists(path : String) : Long {
        val file = File(path)
        return if(file.exists()) file.length() else 0L
    }

    fun failAndCleanup(path : String) {
        val file = File(path)
        if(file.exists()) file.delete()
    }

}