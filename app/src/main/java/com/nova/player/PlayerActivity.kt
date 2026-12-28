package com.nova.player

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class PlayerActivity : ComponentActivity() {
    private lateinit var player: ExoPlayer
    private val handler = Handler(Looper.getMainLooper())
    private val saver = object : Runnable {
        override fun run() { save(); handler.postDelayed(this, 5000) }
    }
    private val prefs by lazy { getSharedPreferences("positions", MODE_PRIVATE) }
    private val key get() = intent.data.toString()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val uri = intent.data ?: return finish()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
        player = ExoPlayer.Builder(this, DefaultRenderersFactory(this).setEnableDecoderFallback(true))
            .setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(), true)
            .setHandleAudioBecomingNoisy(true)
            .build()
        player.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                Toast.makeText(this@PlayerActivity, "无法播放：${error.errorCodeName}", Toast.LENGTH_LONG).show()
            }
        })
        setContentView(PlayerView(this).also {
            it.player = player
            it.setShowSubtitleButton(true)
        })
        player.setMediaItem(MediaItem.fromUri(uri), prefs.getLong(key, 0L))
        player.prepare()
        player.play()
    }

    private fun save() {
        if (!::player.isInitialized || player.playerError != null) return
        when (player.playbackState) {
            Player.STATE_ENDED -> prefs.edit().remove(key).apply()
            Player.STATE_READY -> prefs.edit().putLong(key, player.currentPosition).apply()
        }
    }

    override fun onStart() { super.onStart(); handler.post(saver) }

    override fun onStop() {
        handler.removeCallbacks(saver)
        save()
        if (::player.isInitialized) player.pause()
        super.onStop()
    }

    override fun onDestroy() {
        if (::player.isInitialized) player.release()
        super.onDestroy()
    }
}
