package com.akkiei.lastsecond.game

enum class Phase { INTRO, READY, RUNNING, RESULT, GAME_OVER }

// Null time means no tap, distinct from a measured late tap.
data class Result(val remainingUs: Long?, val rating: Rating, val points: Int)

/** Single-threaded. All timestamps are uptime milliseconds. */
class GameEngine(
    readyAtMs: Long,
    checkpoint: DailyProgress? = null,
    private val pick: (Round?) -> Round = RoundPicker()::next
) {
    val dailyDay = checkpoint?.day
    var continued = false
        private set
    val canContinue get() = phase == Phase.GAME_OVER && !continued && dailyDay == null && !round.practice
    val finalDailyRound get() = dailyDay != null && round.number == DAILY_LENGTH

    var round = pick(null)
        private set
    var phase = if (round.introduction) Phase.INTRO else Phase.READY
        private set
    var run = checkpoint?.run ?: Run()
        private set
    var result: Result? = null
        private set
    var timing = checkpoint?.timing ?: Timing()
        private set
    var perfects = checkpoint?.perfects ?: 0
        private set
    var bestCombo = checkpoint?.bestCombo ?: 0
        private set
    var closestUs: Long? = checkpoint?.closestUs
        private set

    var tapElapsedMs: Long? = null
        private set
    var deliveryDelayMs: Long? = null
        private set

    private var phaseStart = readyAtMs

    fun elapsedMs(nowMs: Long) = (nowMs - phaseStart).coerceAtLeast(0)

    fun remainingUs(nowMs: Long): Long {
        check(phase == Phase.RUNNING)
        return round.curve.remainingUs(nowMs - phaseStart)
    }

    fun acknowledge(nowMs: Long) {
        if (phase == Phase.INTRO) enter(Phase.READY, nowMs)
    }

    fun frame(nowMs: Long) {
        val elapsed = nowMs - phaseStart
        when (phase) {
            Phase.INTRO -> Unit
            Phase.READY -> if (elapsed >= round.readyMs) enter(Phase.RUNNING, nowMs)
            Phase.RUNNING -> if (elapsed >= round.curve.zeroAtMs + 300) finish(null, nowMs)
            Phase.RESULT -> if (elapsed >= 1200 && !needsNextButton) advance(nowMs)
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
            Phase.RESULT -> if (!needsNextButton && downMs - phaseStart >= 400) advance(deliveredMs)
            else -> Unit
        }
    }

    val needsNextButton get() = round.practice || (run.lives > 0 && !finalDailyRound)

    fun nextButton(nowMs: Long) {
        if (phase == Phase.RESULT && needsNextButton && nowMs - phaseStart >= 400) advance(nowMs)
    }

    fun resume(nowMs: Long) {
        if (phase == Phase.RUNNING || phase == Phase.READY) enter(Phase.READY, nowMs)
    }

    private fun finish(timeUs: Long?, nowMs: Long) {
        val rating = timeUs?.let(round::classify) ?: Rating.LATE
        val base = run.after(rating)
        val updated = if (round.boss == null) base else base.copy(score = base.score + (base.score - run.score))
        result = Result(timeUs, rating, updated.score - run.score).also { timing = timing.add(it) }
        if (rating == Rating.PERFECT) perfects++
        bestCombo = maxOf(bestCombo, updated.combo)
        if (timeUs != null && timeUs >= 0) closestUs = minOf(closestUs ?: timeUs, timeUs)
        run = updated
        enter(Phase.RESULT, nowMs)
    }

    fun revive(nowMs: Long) {
        if (!canContinue) return
        continued = true
        run = run.copy(lives = 1, combo = 0)
        advance(nowMs)
    }

    fun checkpoint(): DailyProgress {
        check(result != null)
        return DailyProgress(checkNotNull(dailyDay), round.number, run, perfects, bestCombo, closestUs, timing)
    }

    private fun advance(nowMs: Long) {
        if (round.practice) run = Run()
        if (run.lives == 0 || finalDailyRound) return enter(Phase.GAME_OVER, nowMs)
        round = pick(round)
        result = null
        tapElapsedMs = null
        deliveryDelayMs = null
        enter(if (round.introduction) Phase.INTRO else Phase.READY, nowMs)
    }

    private fun enter(next: Phase, nowMs: Long) {
        phase = next
        phaseStart = nowMs
    }
}
