package com.akkiei.lastsecond

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.VibrationEffect
import android.os.Vibrator
import com.akkiei.lastsecond.game.*

class Feedback(context: Context) {
    private val vibrator = context.getSystemService(Vibrator::class.java)
    private val pool = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    ).build()
    private val click = pool.load(context, R.raw.click, 1)
    private val bell = pool.load(context, R.raw.bell, 1)
    private val buzz = pool.load(context, R.raw.buzz, 1)
    private val pop = pool.load(context, R.raw.pop, 1)
    private val shift = pool.load(context, R.raw.shift, 1)
    private val scareSounds = ScareSound.entries.associateWith { sound ->
        val resource = when (sound) {
            ScareSound.SNARL -> R.raw.snarl
            ScareSound.WAIL -> R.raw.wail
            ScareSound.SCRAPE -> R.raw.scrape
            ScareSound.HISS -> R.raw.hiss
        }
        pool.load(context, resource, 1)
    }
    private val heart = pool.load(context, R.raw.decoy_pulse, 1)
    private val voice = pool.load(context, R.raw.decoy_countdown, 1)
    private var scareStream = 0
    private var lastElapsed = -1L
    private var last = Long.MAX_VALUE

    private fun play(id: Int, rate: Float = 1f, level: Float = .65f) {
        pool.play(id, level, level, 1, 0, rate)
    }

    fun ready(trick: Trick, s: Settings) {
        lastElapsed = -1L
        last = Long.MAX_VALUE
        if (s.audio) when (trick) {
            Trick.PLAIN -> Unit
            Trick.BLACKOUT -> play(pop, .72f)
            Trick.SPEED_SHIFT -> play(shift, 1.5f)
            Trick.FAKEOUT -> play(pop, 1.6f)
            else -> play(pop, .82f + trick.family.ordinal * .13f)
        }
    }

    fun tick(r: Round, us: Long, elapsedMs: Long, s: Settings) {
        val previousMs = lastElapsed
        lastElapsed = elapsedMs
        val previous = last
        last = us
        if (us <= 0) return
        if (s.jumpScares && r.ghost?.starts(previousMs, elapsedMs) == true) {
            val effect = when (r.ghost.visual) {
                ScareVisual.HEARTBEAT -> heart
                ScareVisual.COUNTDOWN -> voice
                ScareVisual.FALSE_TAP -> click
                ScareVisual.GAME_OVER -> buzz
                ScareVisual.CONGRATS -> bell
                else -> scareSounds.getValue(r.ghost.sound)
            }
            if (s.audio) scareStream = pool.play(effect, .55f, .55f, 1, 0, 1f)
            if (s.haptic && vibrator?.hasVibrator() == true) {
                vibrator.vibrate(if (r.ghost.visual == ScareVisual.FALSE_TAP)
                    VibrationEffect.createOneShot(16, 70) else VibrationEffect.createOneShot(55, 180))
            }
            return
        }
        if (!s.audio || previous == Long.MAX_VALUE || r.trick.family == Family.VISIBILITY ||
            r.trick.family == Family.CONTACT || r.has(Trick.BLINK) || r.has(Trick.MISSING_DIGITS)) return
        val step = if (us <= 2_000_000) 500_000 else 1_000_000
        when {
            r.shifted(us) && !r.shifted(previous) -> play(shift)
            (previous - 1) / step != (us - 1) / step -> play(click, if (step == 500_000) 1.6f else 1f, .35f)
        }
    }

    fun result(result: Result, combo: Int, s: Settings) {
        if (scareStream != 0) pool.stop(scareStream)
        if (s.audio) {
            if (result.remainingUs != null) play(click)
            when (result.rating) {
                Rating.PERFECT -> play(bell, 1f + .12f * (combo - 1), 1f)
                Rating.EARLY -> play(pop)
                Rating.LATE -> play(buzz)
                else -> play(bell, .8f)
            }
        }
        if (s.haptic && vibrator?.hasVibrator() == true) {
            vibrator.vibrate(when (result.rating) {
                Rating.PERFECT -> VibrationEffect.createWaveform(longArrayOf(0, 22, 45, 22), -1)
                Rating.LATE -> VibrationEffect.createOneShot(140, 215)
                else -> VibrationEffect.createOneShot(16, 70)
            })
        }
    }

    fun silence() {
        pool.autoPause()
        vibrator?.cancel()
    }

    fun release() = pool.release()
}
