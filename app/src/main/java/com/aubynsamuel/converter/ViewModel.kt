package com.aubynsamuel.converter

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ImageConverterViewModel : ViewModel() {

    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri: StateFlow<Uri?> = _selectedImageUri.asStateFlow()

    private val _processedImageUri = MutableStateFlow<Uri?>(null)
    val processedImageUri: StateFlow<Uri?> = _processedImageUri.asStateFlow()

    private val _outputFormat = MutableStateFlow(Bitmap.CompressFormat.JPEG)
    val outputFormat: StateFlow<Bitmap.CompressFormat> = _outputFormat.asStateFlow()

    private val _compressionQuality = MutableStateFlow(80)
    val compressionQuality: StateFlow<Int> = _compressionQuality.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun selectImage(uri: Uri?) {
        _selectedImageUri.value = uri
        _processedImageUri.value = null
        _message.value = null
    }

    fun setOutputFormat(format: Bitmap.CompressFormat) {
        _outputFormat.value = format
    }

    fun setCompressionQuality(quality: Int) {
        _compressionQuality.value = quality
    }

    @RequiresApi(Build.VERSION_CODES.R)
    fun processAndSaveImage(context: Context) {
        val currentUri = _selectedImageUri.value
        if (currentUri == null) {
            _message.value = "Please select an image first."
            return
        }

        _isLoading.value = true
        _message.value = null

        viewModelScope.launch {
            val processedBytes = ImageProcessor.processImage(
                context,
                currentUri,
                _outputFormat.value,
                _compressionQuality.value
            )

            if (processedBytes != null) {
                val savedUri = ImageProcessor.saveImageToGallery(
                    context,
                    processedBytes,
                    _outputFormat.value
                )
                if (savedUri != null) {
                    _processedImageUri.value = savedUri
                    _message.value = "Image processed and saved successfully!"
                } else {
                    _message.value = "Failed to save image."
                }
            } else {
                _message.value = "Image processing failed."
            }
            _isLoading.value = false
        }
    }

    fun consumeMessage() {
        _message.value = null
    }
}
