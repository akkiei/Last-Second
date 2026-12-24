package com.akashshukla.lastsecond.game

// Timer microseconds consumed per real millisecond, including fractional rates.
enum class Speed(val usPerMs: Long) {
    FROZEN(0), HARD_SLOW(600), SLOW(750), NORMAL(1000), FAST(1250), HARD_FAST(1500)
}

data class Stretch(val durationMs: Long, val speed: Speed) {
    init { require(durationMs > 0) }
}

data class TimeCurve(
    val startMs: Long,
    val stretches: List<Stretch> = emptyList(),
    val finalSpeed: Speed = Speed.NORMAL
) {
    init {
        require(startMs > 0 && finalSpeed != Speed.FROZEN)
    }

    // First whole uptime millisecond at or past zero. Grace uses real time.
    val zeroAtMs: Long = run {
        var remaining = startMs * 1000
        var elapsed = 0L
        for (part in stretches) {
            remaining -= part.durationMs * part.speed.usPerMs
            require(remaining > 0) { "All transitions must occur before zero" }
            elapsed += part.durationMs
        }
        elapsed + (remaining + finalSpeed.usPerMs - 1) / finalSpeed.usPerMs
    }

    fun remainingUs(elapsedMs: Long): Long {
        var elapsed = elapsedMs.coerceAtLeast(0)
        var remaining = startMs * 1000
        for (part in stretches) {
            if (elapsed < part.durationMs) return remaining - elapsed * part.speed.usPerMs
            remaining -= part.durationMs * part.speed.usPerMs
            elapsed -= part.durationMs
        }
        return remaining - elapsed * finalSpeed.usPerMs
    }
}
