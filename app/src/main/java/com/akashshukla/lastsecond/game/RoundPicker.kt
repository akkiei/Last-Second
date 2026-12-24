package com.akashshukla.lastsecond.game

import kotlin.random.Random

enum class Trick { PLAIN, BLACKOUT, SPEED_SHIFT, FAKEOUT }

data class Round(val number: Int, val trick: Trick, val curve: TimeCurve, val realSlot: Int = 0) {
    val hard get() = number >= 13
    val hideAtMs get() = if (hard) 2800 else 2000
    val decoys get() = if (hard) 4 else 2
}

class RoundPicker(private val random: Random = Random.Default) {
    private var lastSlot = -1

    fun next(previous: Round? = null): Round {
        val number = (previous?.number ?: 0) + 1
        val trick = when (number) {
            in 1..3 -> Trick.PLAIN
            4 -> Trick.BLACKOUT
            5 -> Trick.SPEED_SHIFT
            6 -> Trick.FAKEOUT
            else -> {
                // A 1/6 chance after a trick yields 1/7 plain overall without repeats.
                if (previous?.trick != Trick.PLAIN && random.nextInt(6) == 0) Trick.PLAIN
                else Trick.entries.filter { it != Trick.PLAIN && it != previous?.trick }.random(random)
            }
        }
        val start = if (number <= 6) 5000L else random.nextLong(300, 501) * 10
        val curve = if (trick == Trick.SPEED_SHIFT) {
            val faster = random.nextBoolean()
            val speed = if (number >= 13) {
                if (faster) Speed.HARD_FAST else Speed.HARD_SLOW
            } else {
                if (faster) Speed.FAST else Speed.SLOW
            }
            val shift = random.nextLong(1000, start - 1500 + 1)
            TimeCurve(start, listOf(Stretch(shift, Speed.NORMAL)), speed)
        } else TimeCurve(start)
        if (trick == Trick.FAKEOUT) {
            val count = if (number >= 13) 5 else 3
            lastSlot = (0 until count).filter { it != lastSlot }.random(random)
            return Round(number, trick, curve, lastSlot)
        }
        return Round(number, trick, curve)
    }
}

fun Round.hidden(us: Long) = trick == Trick.BLACKOUT && us <= hideAtMs * 1000L
fun Round.shifted(us: Long) = trick == Trick.SPEED_SHIFT &&
    us <= (curve.startMs - curve.stretches.first().durationMs) * 1000L

private val decoyRates = intArrayOf(123, 81, 145, 92, 112)

fun Round.displayUs(slot: Int, realUs: Long): Long {
    if (slot == realSlot) return realUs.coerceAtLeast(0)
    val start = curve.startMs * 1000
    val rate = decoyRates[slot]
    return (start - (start - realUs) * rate / 100).coerceAtLeast(0)
}

// V1 timers start at most five seconds from zero. Reuse labels in the draw loop.
private val faces = Array(501) { formatTime(it * 10_000L) }

fun Round.face(realUs: Long, slot: Int = realSlot): String {
    if (hidden(realUs)) return "?.??"
    if (slot == realSlot && realUs < 0) return "LATE"
    val us = displayUs(slot, realUs)
    return faces.getOrNull((us / 10_000).toInt()) ?: formatTime(us)
}
