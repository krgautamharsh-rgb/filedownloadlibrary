package com.example.filedownloadlibrary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.filedownloadlibrary.CacheLibrary.myCacheLib.CacheLib
import com.example.filedownloadlibrary.ui.screens.CacheLibraryScreen
import com.example.filedownloadlibrary.ui.screens.FileDownloaderScreen
import com.example.filedownloadlibrary.ui.screens.ImageLibraryScreen
import com.example.filedownloadlibrary.ui.theme.FileDownloadLibraryTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var cacheLib: CacheLib

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FileDownloadLibraryTheme {
                MainScreen(cacheLib = cacheLib)
            }
        }
    }
}

private data class TabItem(
    val title: String,
    val icon: ImageVector
)

private val tabs = listOf(
    TabItem("Downloader", Icons.Default.Build),
    TabItem("Image", Icons.Default.Star),
    TabItem("Cache", Icons.Default.Info)
)

@Composable
private fun MainScreen(cacheLib: CacheLib) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> FileDownloaderScreen(modifier = Modifier.padding(innerPadding))
            1 -> ImageLibraryScreen(modifier = Modifier.padding(innerPadding))
            2 -> CacheLibraryScreen(cacheLib = cacheLib, modifier = Modifier.padding(innerPadding))
        }
    }
}