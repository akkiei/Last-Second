package com.akkiei.lastsecond

import android.animation.ValueAnimator
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.akkiei.lastsecond.game.Phase
import com.akkiei.lastsecond.game.Trick

internal fun musicLevel(play: Play?, remainingUs: Long): Float = when {
    play == null || play.phase == Phase.GAME_OVER -> .28f
    play.phase == Phase.RESULT -> .12f
    play.round.has(Trick.BLACKOUT) -> 0f
    play.phase == Phase.RUNNING && remainingUs <= 2_000_000L -> .045f
    play.run.lives == 1 -> .21f
    play.run.lives == 2 -> .18f
    else -> .15f
}

@Composable
internal fun GameMusic(enabled: Boolean, play: Play?, timer: LongState) {
    val context = LocalContext.current.applicationContext
    val music = remember(context) { MusicPlayer(context) }
    DisposableEffect(music) { onDispose { music.release() } }
    // Only the two-second crossing changes the mix during an ordinary countdown.
    val level by remember(play, timer) {
        derivedStateOf { musicLevel(play, if (play?.phase == Phase.RUNNING) timer.longValue else 0L) }
    }
    LifecycleResumeEffect(enabled, music) {
        if (enabled) music.enable()
        onPauseOrDispose { music.disable() }
    }
    val lives = play?.takeIf { it.phase != Phase.GAME_OVER }?.run?.lives ?: 3
    LaunchedEffect(level, music, lives) { music.mix(level, lives) }
}

internal class MusicPlayer(private val context: Context) {
    private val manager = context.getSystemService(AudioManager::class.java)
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
    private var player: MediaPlayer? = null
    private var ready = false
    private var enabled = false
    private var focused = false
    private var target = 0f
    private var volume = 0f
    private var fade: ValueAnimator? = null
    private val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(attributes)
        .setWillPauseWhenDucked(true)
        .setOnAudioFocusChangeListener { change ->
            focused = enabled && change == AudioManager.AUDIOFOCUS_GAIN
            update()
        }.build()

    fun enable() {
        enabled = true
        if (player == null) {
            val track = MediaPlayer()
            player = track
            try {
                track.setAudioAttributes(attributes)
                context.resources.openRawResourceFd(R.raw.pocket_arcade).use { fd ->
                    track.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
                }
                track.isLooping = true
                track.setOnErrorListener { _, _, _ -> release(); true }
                track.setOnPreparedListener {
                    if (it === player) {
                        ready = true
                        if (enabled) requestFocus()
                    }
                }
                track.prepareAsync()
            } catch (e: java.io.IOException) {
                release()
            }
        } else if (ready) requestFocus()
    }

    private fun requestFocus() {
        focused = manager.requestAudioFocus(focus) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        update()
    }

    private var tempo = 1f
    private var appliedTempo = 1f

    fun mix(level: Float, lives: Int) {
        tempo = 1f + (3 - lives.coerceIn(1, 3)) * .055f
        target = level
        update()
    }

    private fun update() {
        val track = player ?: return
        if (!ready) return
        fade?.cancel()
        if (!enabled || !focused) {
            if (track.isPlaying) track.pause()
            volume = 0f
            return
        }
        if (!track.isPlaying) {
            track.setVolume(0f, 0f)
            track.start()
        }
        if (tempo != appliedTempo) {
            try {
                track.playbackParams = track.playbackParams.setSpeed(tempo).setPitch(1f)
                appliedTempo = tempo
            } catch (_: IllegalArgumentException) {
                // Some device decoders only support normal playback speed.
            }
        }
        if (target == volume) return
        fade = ValueAnimator.ofFloat(volume, target).apply {
            duration = if (target < volume) 220L else 400L
            addUpdateListener {
                volume = it.animatedValue as Float
                track.setVolume(volume, volume)
            }
            start()
        }
    }

    fun disable() {
        if (!enabled) return
        enabled = false
        focused = false
        update()
        manager.abandonAudioFocusRequest(focus)
    }

    fun release() {
        ready = false
        fade?.cancel()
        disable()
        player?.release()
        player = null
        appliedTempo = 1f
        volume = 0f
    }
}
