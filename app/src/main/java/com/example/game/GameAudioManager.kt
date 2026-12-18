package com.example.game

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R

enum class SfxType {
    STEP,
    CHOP,
    MINE,
    SWORD,
    HIT,
    COIN,
    WATER,
    BUILD,
    LEVELUP
}

class GameAudioManager(context: Context) {
    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private val soundPool: SoundPool
    private val soundIds = mutableMapOf<SfxType, Int>()

    var muted by mutableStateOf(false)
        private set

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()

        soundIds[SfxType.STEP] = soundPool.load(appContext, R.raw.sfx_step, 1)
        soundIds[SfxType.CHOP] = soundPool.load(appContext, R.raw.sfx_chop, 1)
        soundIds[SfxType.MINE] = soundPool.load(appContext, R.raw.sfx_mine, 1)
        soundIds[SfxType.SWORD] = soundPool.load(appContext, R.raw.sfx_sword, 1)
        soundIds[SfxType.HIT] = soundPool.load(appContext, R.raw.sfx_hit, 1)
        soundIds[SfxType.COIN] = soundPool.load(appContext, R.raw.sfx_coin, 1)
        soundIds[SfxType.WATER] = soundPool.load(appContext, R.raw.sfx_water, 1)
        soundIds[SfxType.BUILD] = soundPool.load(appContext, R.raw.sfx_build, 1)
        soundIds[SfxType.LEVELUP] = soundPool.load(appContext, R.raw.sfx_levelup, 1)
    }

    fun startBgm() {
        if (muted) return
        try {
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer.create(appContext, R.raw.bgm_valley)?.apply {
                    isLooping = true
                    setVolume(0.36f, 0.36f)
                }
            }
            if (mediaPlayer?.isPlaying == false) {
                mediaPlayer?.start()
            }
        } catch (_: Exception) {
            // Ignore audio focus/device errors safely
        }
    }

    fun pauseBgm() {
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        } catch (_: Exception) {
        }
    }

    fun toggleMute() {
        muted = !muted
        if (muted) {
            pauseBgm()
        } else {
            startBgm()
        }
    }

    fun playSfx(type: SfxType, volume: Float = 0.72f, rate: Float = 1.0f) {
        if (muted) return
        val id = soundIds[type] ?: return
        try {
            soundPool.play(id, volume, volume, 1, 0, rate)
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        try {
            soundPool.release()
        } catch (_: Exception) {
        }
    }
}

@Composable
fun rememberGameAudioManager(): GameAudioManager {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val manager = remember(context) { GameAudioManager(context) }

    DisposableEffect(manager, lifecycleOwner) {
        manager.startBgm()
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> manager.startBgm()
                Lifecycle.Event.ON_PAUSE -> manager.pauseBgm()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            manager.release()
        }
    }
    return manager
}
