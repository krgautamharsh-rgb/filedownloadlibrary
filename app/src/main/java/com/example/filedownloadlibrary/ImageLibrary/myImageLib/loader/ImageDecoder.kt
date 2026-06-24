package com.example.filedownloadlibrary.ImageLibrary.myImageLib.loader

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.filedownloadlibrary.ImageLibrary.myImageLib.ImageKey

class ImageDecoder {

    fun decode(byteArray: ByteArray,imageKey: ImageKey) : Bitmap {
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
            BitmapFactory.decodeByteArray(byteArray,0,byteArray.size,this)
            inSampleSize = calculateSampleSize(this,imageKey.height,imageKey.width)
            inJustDecodeBounds = false
        }

        return BitmapFactory.decodeByteArray(byteArray,0,byteArray.size,options)
    }

    private fun calculateSampleSize(
        options : BitmapFactory.Options,
        reqHeight : Int,
        reqWidth : Int,
    ): Int{
        val (height,width)= options.outHeight to options.outWidth
        var inSampleSize = 1
        if(height > reqHeight || width > reqWidth){
            val halfHeight = height/2
            val halfWidth = width/2
            while(halfHeight/ inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth){
                inSampleSize *=2
            }

        }
        return inSampleSize
    }


}