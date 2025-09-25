package com.aubynsamuel.converter

import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.composables.core.ScrollArea
import com.composables.core.Thumb
import com.composables.core.VerticalScrollbar
import com.composables.core.rememberScrollAreaState


@RequiresApi(Build.VERSION_CODES.R)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageConverterScreen() {
    val viewModel: ImageConverterViewModel = viewModel()
    val context = LocalContext.current

    val selectedImageUri by viewModel.selectedImageUri.collectAsState()
    val processedImageUri by viewModel.processedImageUri.collectAsState()
    val outputFormat by viewModel.outputFormat.collectAsState()
    val compressionQuality by viewModel.compressionQuality.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val message by viewModel.message.collectAsState()
    val scrollState = rememberScrollState()
    val state = rememberScrollAreaState(scrollState)

    LaunchedEffect(message) {
        message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.consumeMessage()
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            viewModel.selectImage(uri)
        }
    )

    Scaffold { innerPadding ->
        ScrollArea(state = state) {
            Column(
                modifier = Modifier
                    .verticalScroll(scrollState)
                    .fillMaxSize()
                    .padding(16.dp)
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Image Converter & Compressor",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Button(
                    onClick = { imagePicker.launch("image/*") },
                    enabled = !isLoading
                ) {
                    Text("Select Image")
                }

                selectedImageUri?.let { uri ->
                    Image(
                        painter = rememberAsyncImagePainter(uri),
                        contentDescription = "Selected Image Preview",
                        modifier = Modifier
                            .size(200.dp)
                            .fillMaxWidth(),
                        contentScale = ContentScale.Fit
                    )
                    Text("Original Image Selected", style = MaterialTheme.typography.bodySmall)
                } ?: Text("No image selected", style = MaterialTheme.typography.bodySmall)


                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    thickness = 5.dp,
                    color = MaterialTheme.colorScheme.primary
                )

                // Output Format Selection
                Text("Output Format:", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = outputFormat == Bitmap.CompressFormat.JPEG,
                        onClick = { viewModel.setOutputFormat(Bitmap.CompressFormat.JPEG) },
                        label = { Text("JPEG") }
                    )

                    FilterChip(
                        selected = outputFormat == Bitmap.CompressFormat.PNG,
                        onClick = { viewModel.setOutputFormat(Bitmap.CompressFormat.PNG) },
                        label = { Text("PNG") }
                    )

                    FilterChip(
                        selected = outputFormat == Bitmap.CompressFormat.WEBP,
                        onClick = { viewModel.setOutputFormat(Bitmap.CompressFormat.WEBP) },
                        label = { Text("WebP") }
                    )
                }

                if (outputFormat != Bitmap.CompressFormat.PNG) {
                    Text(
                        "Compression Quality: $compressionQuality%",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Slider(
                        value = compressionQuality.toFloat(),
                        onValueChange = { viewModel.setCompressionQuality(it.toInt()) },
                        valueRange = 0f..100f,
                        steps = 99,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        "PNG is lossless, quality setting is not applicable.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }


                Button(
                    onClick = { viewModel.processAndSaveImage(context) },
                    enabled = selectedImageUri != null && !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Processing...")
                    } else {
                        Text("Convert & Save Image")
                    }
                }

                processedImageUri?.let { uri ->
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        thickness = 5.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Processed Image Preview:", style = MaterialTheme.typography.titleMedium)
                    Image(
                        painter = rememberAsyncImagePainter(uri),
                        contentDescription = "Processed Image Preview",
                        modifier = Modifier
                            .size(200.dp)
                            .fillMaxWidth(),
                        contentScale = ContentScale.Fit
                    )
                    Text(
                        "Saved to Gallery: ImageConverter folder",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            VerticalScrollbar(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .fillMaxHeight()
            ) {
                Thumb(
                    modifier = Modifier.background(
                        MaterialTheme.colorScheme.onBackground, RoundedCornerShape(100)
                    ),
                )
            }
        }
    }
}
