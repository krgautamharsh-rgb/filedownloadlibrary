package com.example.filedownloadlibrary.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.CacheCallback
import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.CacheConfig
import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.CacheLib
import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.EvictionPolicy
import javax.inject.Inject

@Composable
fun CacheLibraryScreen(cacheLib: CacheLib, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var key by remember { mutableStateOf("test_key") }
    var value by remember { mutableStateOf("Hello from cache!") }
    var result by remember { mutableStateOf("") }
    var initialized by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Cache Library", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(16.dp))

        // Init button
        if (!initialized) {
            Button(onClick = {
                cacheLib.init(CacheConfig(
                    maxMemoryCacheSize = 5 * 1024 * 1024,
                    maxDiskCacheSize = 20 * 1024 * 1024,
                    evictionPolicy = EvictionPolicy.LRU
                ))
                initialized = true
                Toast.makeText(context, "Cache initialized", Toast.LENGTH_SHORT).show()
            }) {
                Text("Initialize Cache")
            }
            return
        }

        OutlinedTextField(
            value = key,
            onValueChange = { key = it },
            label = { Text("Key") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = value,
            onValueChange = { value = it },
            label = { Text("Value") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(onClick = {
                cacheLib.put(key, value.toByteArray(), object : CacheCallback<String> {
                    override fun onSuccess(data: String?) {
                        result = "PUT success: $data"
                    }

                    override fun onError(e: Exception) {
                        result = "PUT error: ${e.message}"
                    }
                })
            }) {
                Text("Put")
            }

            Spacer(Modifier.width(8.dp))

            Button(onClick = {
                cacheLib.get(key, object : CacheCallback<ByteArray> {
                    override fun onSuccess(data: ByteArray?) {
                        result = if (data != null) {
                            "GET: ${String(data)}"
                        } else {
                            "GET: null (not found)"
                        }
                    }

                    override fun onError(e: Exception) {
                        result = "GET error: ${e.message}"
                    }
                })
            }) {
                Text("Get")
            }

            Spacer(Modifier.width(8.dp))

            OutlinedButton(onClick = {
                cacheLib.remove(key, object : CacheCallback<String> {
                    override fun onSuccess(data: String?) {
                        result = "Removed: $key"
                    }

                    override fun onError(e: Exception) {
                        result = "Remove error: ${e.message}"
                    }
                })
            }) {
                Text("Remove")
            }
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(onClick = {
            cacheLib.clearAll(object : CacheCallback<String> {
                override fun onSuccess(data: String?) {
                    result = "Cache cleared"
                }

                override fun onError(e: Exception) {
                    result = "Clear error: ${e.message}"
                }
            })
        }) {
            Text("Clear All")
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = result,
            style = MaterialTheme.typography.bodyLarge,
            color = if (result.contains("error", ignoreCase = true))
                MaterialTheme.colorScheme.error
            else
                MaterialTheme.colorScheme.primary
        )
    }
}
