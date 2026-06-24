package com.example.filedownloadlibrary.ImageLibrary.myImageLib.target

import android.graphics.Bitmap
import android.widget.ImageView
import androidx.core.view.isVisible
import com.example.filedownloadlibrary.ImageLibrary.myImageLib.target.ImageTarget
import java.lang.ref.WeakReference

class ImageViewTarget(imageView: ImageView) : ImageTarget {

    private val weakReference = WeakReference(imageView)

    override fun onStarted() {

    }

    override fun onFinished(bitmap : Bitmap) {
        weakReference.get()?.setImageBitmap(bitmap)
    }

    override fun onFailed(message : String) {
    }

    override fun isValid() : Boolean{
        return weakReference.get()?.isVisible ?: false
    }
}