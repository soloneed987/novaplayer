package com.nova.player

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.format.DateUtils
import android.text.format.Formatter
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class Video(val id: Long, val name: String, val duration: Long, val size: Long)

private fun scan(context: Context): List<Video> {
    val columns = arrayOf(
        MediaStore.Video.Media._ID, MediaStore.Video.Media.DISPLAY_NAME,
        MediaStore.Video.Media.DURATION, MediaStore.Video.Media.SIZE
    )
    val result = mutableListOf<Video>()
    context.contentResolver.query(
        MediaStore.Video.Media.EXTERNAL_CONTENT_URI, columns, null, null,
        "${MediaStore.Video.Media.DATE_ADDED} DESC"
    )?.use {
        while (it.moveToNext()) {
            result += Video(it.getLong(0), it.getString(1) ?: "未命名", it.getLong(2), it.getLong(3))
        }
    }
    return result
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme()) { Surface(Modifier.fillMaxSize()) { Library() } } }
    }
}

@Composable
private fun Library() {
    val context = LocalContext.current
    val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_VIDEO
        else Manifest.permission.READ_EXTERNAL_STORAGE
    var granted by remember { mutableStateOf(false) }
    var videos by remember { mutableStateOf<List<Video>?>(null) }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    LaunchedEffect(Unit) { request.launch(permission) }
    LaunchedEffect(granted) {
        if (granted) videos = withContext(Dispatchers.IO) { scan(context) }
    }
    Column(Modifier.safeDrawingPadding()) {
        Text("视频", Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge)
        when {
            !granted -> Button({ request.launch(permission) }, Modifier.padding(16.dp)) { Text("授权访问视频") }
            videos == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
            videos!!.isEmpty() -> Text("没有找到视频", Modifier.padding(16.dp))
            else -> LazyColumn {
                items(videos!!, key = { it.id }) { video ->
                    ListItem(
                        headlineContent = { Text(video.name, maxLines = 2) },
                        supportingContent = {
                            Text(DateUtils.formatElapsedTime(video.duration / 1000) + " · " +
                                Formatter.formatShortFileSize(context, video.size))
                        },
                        modifier = Modifier.clickable {
                            val uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, video.id)
                            context.startActivity(Intent(context, PlayerActivity::class.java).setData(uri))
                        }
                    )
                }
            }
        }
    }
}
