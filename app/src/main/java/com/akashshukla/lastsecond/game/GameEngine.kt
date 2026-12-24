package com.akashshukla.lastsecond.game

enum class Phase { READY, RUNNING, RESULT, GAME_OVER }

// Null time means no tap, distinct from a measured late tap.
data class Result(val remainingUs: Long?, val rating: Rating, val points: Int)

/** Single-threaded. All timestamps are uptime milliseconds. */
class GameEngine(
    readyAtMs: Long,
    private val pick: (Round?) -> Round = RoundPicker()::next
) {
    var round = pick(null)
        private set
    var phase = Phase.READY
        private set
    var run = Run()
        private set
    var result: Result? = null
        private set
    var perfects = 0
        private set
    var bestCombo = 0
        private set
    var closestUs: Long? = null
        private set

    var tapElapsedMs: Long? = null
        private set
    var deliveryDelayMs: Long? = null
        private set

    private var phaseStart = readyAtMs

    fun remainingUs(nowMs: Long): Long {
        check(phase == Phase.RUNNING)
        return round.curve.remainingUs(nowMs - phaseStart)
    }

    fun frame(nowMs: Long) {
        val elapsed = nowMs - phaseStart
        when (phase) {
            Phase.READY -> if (elapsed >= 800) enter(Phase.RUNNING, nowMs)
            Phase.RUNNING -> if (elapsed >= round.curve.zeroAtMs + 300) finish(null, nowMs)
            Phase.RESULT -> if (elapsed >= 1200 && !needsNextButton()) advance(nowMs)
            Phase.GAME_OVER -> Unit
        }
    }

    // Use event time for judging, delivery time for the visible result duration.
    fun tap(downMs: Long, deliveredMs: Long = downMs) {
        if (downMs < phaseStart || deliveredMs < downMs) return
        when (phase) {
            Phase.RUNNING -> {
                val inWindow = downMs - phaseStart < round.curve.zeroAtMs + 300
                if (inWindow) {
                    tapElapsedMs = downMs - phaseStart
                    deliveryDelayMs = deliveredMs - downMs
                }
                finish(if (inWindow) remainingUs(downMs) else null, deliveredMs)
            }
            Phase.RESULT -> if (!needsNextButton() && downMs - phaseStart >= 400) advance(deliveredMs)
            else -> Unit
        }
    }

    private fun needsNextButton() = result?.rating == Rating.LATE && run.lives > 0

    fun nextButton(nowMs: Long) {
        if (phase == Phase.RESULT && needsNextButton() && nowMs - phaseStart >= 400) advance(nowMs)
    }

    fun resume(nowMs: Long) {
        if (phase == Phase.RUNNING || phase == Phase.READY) enter(Phase.READY, nowMs)
    }

    private fun finish(timeUs: Long?, nowMs: Long) {
        val rating = timeUs?.let(::judge) ?: Rating.LATE
        val updated = run.after(rating)
        result = Result(timeUs, rating, updated.score - run.score)
        if (rating == Rating.PERFECT) perfects++
        bestCombo = maxOf(bestCombo, updated.combo)
        if (timeUs != null && timeUs >= 0) closestUs = minOf(closestUs ?: timeUs, timeUs)
        run = updated
        enter(Phase.RESULT, nowMs)
    }

    private fun advance(nowMs: Long) {
        if (run.lives == 0) return enter(Phase.GAME_OVER, nowMs)
        round = pick(round)
        result = null
        tapElapsedMs = null
        deliveryDelayMs = null
        enter(Phase.READY, nowMs)
    }

    private fun enter(next: Phase, nowMs: Long) {
        phase = next
        phaseStart = nowMs
    }
}
