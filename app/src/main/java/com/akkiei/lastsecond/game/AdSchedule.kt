package com.akkiei.lastsecond.game

// All timestamps are elapsed realtime. Each failure delays the next eligible idle window.
internal data class AdSchedule(val dueAt: Long = 0, val failures: Int = 0) {
    fun failed(now: Long): AdSchedule {
        val waits = listOf(30_000L, 120_000L, 300_000L)
        return AdSchedule(now + waits[failures.coerceAtMost(waits.lastIndex)], failures + 1)
    }

    fun waitMs(now: Long) = (dueAt - now).coerceAtLeast(0L)

    companion object {
        const val MAX_AGE_MS = 55L * 60 * 1000
        fun fresh(loadedAt: Long, now: Long) = now - loadedAt in 0 until MAX_AGE_MS
    }
}
