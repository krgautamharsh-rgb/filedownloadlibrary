package com.example.filedownloadlibrary.ImageLibrary.imagelib.loader

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.filedownloadlibrary.ImageLibrary.imagelib.ImageFormat
import com.example.filedownloadlibrary.ImageLibrary.imagelib.ImageKey

/**
 * Strategy interface for decoding raw bytes into a Bitmap.
 */
interface ImageDecoder {
    fun decode(data: ByteArray, key: ImageKey): Bitmap?
}

/**
 * Default decoder that uses BitmapFactory with dimension-aware downsampling.
 */
class DefaultImageDecoder : ImageDecoder {

    override fun decode(data: ByteArray, key: ImageKey): Bitmap? {
        val options = BitmapFactory.Options().apply {
            inPreferredConfig = key.format.bitmapConfig
        }

        // Only do the two-pass decode when target dimensions are specified
        if (key.width > 0 && key.height > 0) {
            options.inJustDecodeBounds = true
            BitmapFactory.decodeByteArray(data, 0, data.size, options)
            options.inSampleSize = calculateInSampleSize(options, key.width, key.height)
            options.inJustDecodeBounds = false
        }

        val bitmap = BitmapFactory.decodeByteArray(data, 0, data.size, options) ?: return null

        // Scale to exact requested dimensions if needed
        return if (key.width > 0 && key.height > 0 &&
            (bitmap.width != key.width || bitmap.height != key.height)
        ) {
            val scaled = Bitmap.createScaledBitmap(bitmap, key.width, key.height, true)
            if (scaled !== bitmap) bitmap.recycle()
            scaled
        } else {
            bitmap
        }
    }

    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        if (reqWidth <= 0 || reqHeight <= 0) return 1

        val (height, width) = options.outHeight to options.outWidth
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}
