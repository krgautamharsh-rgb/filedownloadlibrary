package com.example.filedownloadlibrary.ImageLibrary.imagelib

import android.graphics.Bitmap

/**
 * Supported pixel formats for decoded images.
 */
enum class ImageFormat(val bitmapConfig: Bitmap.Config) {
    ARGB_8888(Bitmap.Config.ARGB_8888),
    RGB_565(Bitmap.Config.RGB_565),
    ALPHA_8(Bitmap.Config.ALPHA_8),
    HARDWARE(Bitmap.Config.HARDWARE)
}
