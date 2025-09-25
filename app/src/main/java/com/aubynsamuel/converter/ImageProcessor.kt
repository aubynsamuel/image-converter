package com.aubynsamuel.converter

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ImageProcessor {

    suspend fun processImage(
        context: Context,
        inputUri: Uri,
        outputFormat: Bitmap.CompressFormat,
        quality: Int,
    ): ByteArray? = withContext(Dispatchers.IO) {
        var inputStream: InputStream? = null
        var originalBitmap: Bitmap? = null
        var outputBytes: ByteArray? = null

        try {
            inputStream = context.contentResolver.openInputStream(inputUri)
            originalBitmap = BitmapFactory.decodeStream(inputStream)

            originalBitmap?.let { bmp ->
                val outputStream = ByteArrayOutputStream()
                bmp.compress(outputFormat, quality, outputStream)
                outputBytes = outputStream.toByteArray()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            inputStream?.close()
            originalBitmap?.recycle()
        }
        outputBytes
    }

    @RequiresApi(Build.VERSION_CODES.R)
    suspend fun saveImageToGallery(
        context: Context,
        imageBytes: ByteArray,
        outputFormat: Bitmap.CompressFormat,
    ): Uri? = withContext(Dispatchers.IO) {
        val extension = when (outputFormat) {
            Bitmap.CompressFormat.JPEG -> "jpg"
            Bitmap.CompressFormat.PNG -> "png"
            Bitmap.CompressFormat.WEBP_LOSSY, Bitmap.CompressFormat.WEBP_LOSSLESS, Bitmap.CompressFormat.WEBP -> "webp"
        }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val filename = "IMG_CONVERTED_${timeStamp}.$extension"

        val resolver = context.contentResolver
        val contentValues = android.content.ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/$extension")
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + File.separator + "ImageConverter"
            )
        }

        var imageUri: Uri? = null
        try {
            imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            imageUri?.let { uri ->
                resolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(imageBytes)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            imageUri?.let { resolver.delete(it, null, null) }
            imageUri = null
        }
        imageUri
    }
}
