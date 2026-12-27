package com.akkiei.lastsecond.game

import kotlin.random.Random

// Frozen generator for the V1 calendar. Gameplay uses only these three bounded operations.
internal class CalendarRandom(day: Long) : Random() {
    private var state = day xor 0x4c415354L
    override fun nextBits(bitCount: Int): Int {
        if (bitCount == 0) return 0
        state = state * 6364136223846793005L + 1442695040888963407L
        return (state ushr (64 - bitCount)).toInt()
    }
    override fun nextInt(until: Int): Int {
        require(until > 0)
        return nextBits(31) % until
    }
    override fun nextBoolean() = nextBits(1) == 1
    override fun nextLong(from: Long, until: Long) = from + nextInt((until - from).toInt())
}

const val DAILY_LENGTH = 10

fun dailyRounds(day: Long): List<Round> {
    val random = CalendarRandom(day)
    val pool = Trick.challenges.takeWhile { it != Trick.EGG_DROP }.toMutableList() // Keep the original daily seed pool.
    return buildList {
        for (number in 1..DAILY_LENGTH) {
            val choices = pool.filter { it.family != lastOrNull()?.trick?.family }
            val trick = choices[random.nextInt(choices.size)]
            pool.remove(trick)
            add(buildRound(trick, number, number > 7, random).copy(introduction = true))
        }
    }
}

data class DailyProgress(
    val day: Long, val completed: Int = 0, val run: Run = Run(),
    val perfects: Int = 0, val bestCombo: Int = 0, val closestUs: Long? = null, val timing: Timing = Timing()
) {
    val finished get() = completed == DAILY_LENGTH || run.lives == 0
    fun encode() = listOf(day, completed, run.score, run.lives, run.combo, perfects,
        bestCombo, closestUs ?: -1, timing.rounds, timing.misses, timing.scored,
        timing.absoluteUs, timing.signedUs, timing.closestUs ?: -1).joinToString("|")

    companion object {
        fun decode(data: String?): DailyProgress? {
            val values = data?.split('|')?.map { it.toLongOrNull() ?: return null } ?: return null
            if (values.size !in listOf(8, 14) || values[1] !in 0L..10L || values[3] !in 0L..3L) return null
            // Earlier builds stored only the score. Never infer missing tap times.
            val timing = if (values.size == 8) Timing() else {
                if (values[8] !in 0..values[1] || values[9] !in 0..values[8] ||
                    values[10] !in 0..(values[8] - values[9]) || values[11] < 0 ||
                    values[12] !in -values[11]..values[11]) return null
                Timing(values[8].toInt(), values[9].toInt(), values[10].toInt(),
                    values[11], values[12], values[13].takeIf { it >= 0 })
            }
            return DailyProgress(values[0], values[1].toInt(), Run(values[2].toInt(),
                values[3].toInt(), values[4].toInt()), values[5].toInt(), values[6].toInt(),
                values[7].takeIf { it >= 0 }, timing)
        }
    }
}

fun dailyEngine(nowMs: Long, checkpoint: DailyProgress): GameEngine {
    require(!checkpoint.finished)
    val schedule = dailyRounds(checkpoint.day)
    return GameEngine(nowMs, checkpoint) { previous -> schedule[previous?.number ?: checkpoint.completed] }
}
