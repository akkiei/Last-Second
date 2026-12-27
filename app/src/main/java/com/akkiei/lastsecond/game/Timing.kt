package com.akkiei.lastsecond.game

import kotlin.math.abs
import kotlin.math.roundToInt

// Errors use the same target-relative clock as scoring, including speed changes.
data class Timing(
    val rounds: Int = 0, val misses: Int = 0, val scored: Int = 0,
    val absoluteUs: Long = 0, val signedUs: Long = 0, val closestUs: Long? = null
) {
    val taps get() = rounds - misses
    val average get() = if (taps > 0) absoluteUs / taps else null
    val accuracy get() = if (rounds > 0) (100.0 * scored / rounds).roundToInt() else null
    val tendency get() = when {
        taps == 0 -> "No taps"
        signedUs > 20000L * taps -> "Early"
        signedUs < -20000L * taps -> "Late"
        else -> "Balanced"
    }
    val rating: String get() {
        val error = average ?: return "No rating"
        return when {
            scored == rounds && error < 40000 -> "Human Stopwatch"
            scored * 5 >= rounds * 4 && error < 110000 -> "Sharp Shooter"
            scored * 5 >= rounds * 3 && error < 310000 -> "Steady Hand"
            else -> "In Training"
        }
    }
    fun add(result: Result): Timing {
        val us = result.remainingUs ?: return copy(rounds = rounds + 1, misses = misses + 1)
        return Timing(rounds + 1, misses, scored + if (result.points > 0) 1 else 0,
            absoluteUs + abs(us), signedUs + us, minOf(closestUs ?: Long.MAX_VALUE, abs(us)))
    }
}

fun Duel.timing() = taps.foldIndexed(Timing()) { i, stats, time ->
    val us = if (time < 0) null else rounds[i].curve.remainingUs(time)
    val rating = us?.let(rounds[i]::classify) ?: Rating.LATE
    stats.add(Result(us, rating, rating.points))
}
