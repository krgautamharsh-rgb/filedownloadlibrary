package com.example.filedownloadlibrary.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.filedownloadlibrary.FileDownloader.FileDownloadCallback
import com.example.filedownloadlibrary.FileDownloader.FileDownloadRequest
import com.example.filedownloadlibrary.FileDownloader.FileDownloader
import com.example.filedownloadlibrary.FileDownloader.FileDownloaderConfig

@Composable
fun FileDownloaderScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var status by remember { mutableStateOf("Idle") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "File Downloader", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(24.dp))

        Text(text = "Status: $status")

        Spacer(Modifier.height(16.dp))

        Button(onClick = {
            status = "Downloading..."
            val fileDownloader = FileDownloader
            fileDownloader.init(FileDownloaderConfig(3))

            val safePath = context.getExternalFilesDir(null)?.absolutePath + "/test_video.mp4"
            val request = FileDownloadRequest(
                url = "https://download.blender.org/peach/bigbuckbunny_movies/BigBuckBunny_320x180.mp4",
                destinationPath = safePath
            )
            val task = fileDownloader.download(request)
            task.addCallback(object : FileDownloadCallback {
                override fun onCompleted() {
                    status = "Completed"
                    Toast.makeText(context, "Download Completed", Toast.LENGTH_SHORT).show()
                }

                override fun onFailed() {
                    status = "Failed"
                    Toast.makeText(context, "Download Failed", Toast.LENGTH_SHORT).show()
                }

                override fun onStopped() {
                    status = "Stopped"
                    Toast.makeText(context, "Download Stopped", Toast.LENGTH_SHORT).show()
                }
            })
        }) {
            Text("Start Download")
        }
    }
}
