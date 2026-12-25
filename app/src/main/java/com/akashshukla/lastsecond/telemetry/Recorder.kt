package com.akashshukla.lastsecond.telemetry

import com.akashshukla.lastsecond.BuildConfig
import com.akashshukla.lastsecond.Settings
import com.akashshukla.lastsecond.game.*
import java.time.LocalDate
import java.util.UUID

class Recorder(private val player: Int) {
    private val runId = UUID.randomUUID().toString()
    private var restarts = 0

    fun restart() { restarts++ }

    fun snapshot(game: GameEngine, settings: Settings): Attempt {
        val r = game.round
        val fake = r.multi
        val result = game.result
        return Attempt(
            BuildConfig.VERSION_NAME, player, runId, LocalDate.now().toString(),
            r.number, if (game.continued) "CONTINUED_${r.key}" else r.key, if (r.hard && r.trick != Trick.PLAIN) "HARD" else "STANDARD",
            r.curve.startMs, r.curve.zeroAtMs, r.curve.stretches.firstOrNull()?.durationMs,
            r.curve.finalSpeed.usPerMs, r.hideAtMs.takeIf { r.trick == Trick.BLACKOUT },
            r.decoys.takeIf { fake }, r.realSlot.takeIf { fake }, Attempt.outcome(result),
            result?.remainingUs, game.tapElapsedMs, game.deliveryDelayMs,
            result?.points ?: 0, game.run.score, game.run.lives, game.run.combo,
            restarts, settings.audio, settings.haptic, settings.reduced
        ).also { restarts = 0 }
    }
}
