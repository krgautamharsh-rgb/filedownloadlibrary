package com.example.filedownloadlibrary.ImageLibrary.myImageLib.target

import android.graphics.Bitmap

interface ImageTarget {

    fun onStarted()

    fun onFinished(bitmap : Bitmap)

    fun onFailed(message : String)

    fun isValid() : Boolean
}