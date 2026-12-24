package com.akashshukla.lastsecond.game

enum class Rating(val points: Int) {
    PERFECT(100), AMAZING(60), GOOD(30), SAFE(10), EARLY(0), LATE(0)
}

fun judge(remainingUs: Long): Rating = when {
    remainingUs < 0 -> Rating.LATE
    remainingUs < 40_000 -> Rating.PERFECT
    remainingUs < 110_000 -> Rating.AMAZING
    remainingUs < 310_000 -> Rating.GOOD
    remainingUs < 1_010_000 -> Rating.SAFE
    else -> Rating.EARLY
}

fun formatTime(remainingUs: Long): String {
    if (remainingUs < 0) {
        val lateMs = -(remainingUs / 1000)
        return if (lateMs == 0L) "<1 ms late" else "$lateMs ms late"
    }
    val hundredths = remainingUs / 10_000
    return "${hundredths / 100}.${(hundredths % 100).toString().padStart(2, '0')}"
}

data class Run(val score: Int = 0, val lives: Int = 3, val combo: Int = 0) {
    fun after(rating: Rating): Run {
        check(lives > 0)
        val multiplier = if (rating == Rating.PERFECT) minOf(combo + 1, 4) else 0
        return Run(
            score + rating.points * maxOf(1, multiplier),
            if (rating == Rating.LATE) lives - 1 else lives,
            multiplier
        )
    }
}
