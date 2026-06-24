package com.example.filedownloadlibrary.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.filedownloadlibrary.ImageLibrary.myImageLib.ImageLib
import com.example.filedownloadlibrary.ImageLibrary.myImageLib.target.ImageTarget

@Composable
fun ImageLibraryScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var imageUrl by remember {
        mutableStateOf("https://www.google.com/images/branding/googlelogo/2x/googlelogo_color_272x92dp.png")
    }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var status by remember { mutableStateOf("Idle") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Image Library", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = imageUrl,
            onValueChange = { imageUrl = it },
            label = { Text("Image URL") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        Button(onClick = {
            status = "Loading..."
            bitmap = null
            ImageLib.with(context)
                .load(imageUrl)
                .setHeightWidth(400, 400)
                .into(object : ImageTarget {
                    override fun onStarted() {
                        status = "Loading..."
                    }

                    override fun onFinished(result: Bitmap) {
                        bitmap = result
                        status = "Loaded (${result.width}x${result.height})"
                    }

                    override fun onFailed(message: String) {
                        status = "Failed: $message"
                    }

                    override fun isValid(): Boolean = true
                })
        }) {
            Text("Load Image")
        }

        Spacer(Modifier.height(8.dp))

        Text(text = "Status: $status")

        Spacer(Modifier.height(16.dp))

        bitmap?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = "Loaded image",
                modifier = Modifier.size(200.dp)
            )
        }
    }
}
