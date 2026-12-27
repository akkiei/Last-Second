package com.akkiei.lastsecond.game

import kotlin.random.Random

// Version 1 uses a fixed order of mechanics and an explicit pseudo-random sequence.
data class Duel(val seed: Int, val rival: List<Long> = emptyList(), val taps: List<Long> = emptyList()) {
    val rounds: List<Round> by lazy {
        val random = CalendarRandom(seed.toLong())
        val pool = Trick.entries.filter { it.family == Family.CONTACT }.take(13).toMutableList()
        List(5) { index ->
            val trick = when (index) {
                1 -> Trick.BLACKOUT
                3 -> Trick.SPEED_SHIFT
                else -> pool.removeAt(random.nextInt(pool.size))
            }
            buildRound(trick, index+1, false, random).copy(practice=true, introduction=true)
        }
    }
    val done get() = taps.size == 5
    fun points(index: Int, time: Long): Int {
        if (time < 0) return 0
        val round = rounds[index]
        return round.classify(round.curve.remainingUs(time)).points
    }
    fun score(times: List<Long>) = times.mapIndexed(::points).sum()
    fun record(time: Long?): Duel {
        check(!done)
        require(time == null || time in 0 until rounds[taps.size].curve.zeroAtMs + 300)
        return copy(taps=taps + (time ?: -1L))
    }
    fun rematch() = Duel(seed, taps)
    fun link(): String {
        check(done)
        return "$WEB_PREFIX$seed/" + taps.joinToString("/") { if (it == -1L) "x" else it.toString() }
    }
    companion object {
        private const val WEB_PREFIX = "https://akkiei.github.io/Last-Second/duel.html#v1/"
        private const val LEGACY_PREFIX = "lastsecond://duel/v1/"
        private val webPayload = Regex("[0-9]{1,9}(/(x|[0-9]{1,4})){5}")

        fun fresh() = Duel(Random.nextInt(1, 1_000_000_000))
        fun parse(text: String): Duel? {
            if (text.length > 512) return null
            val input = text.trim()
            val value = if (WEB_PREFIX in input) {
                val payload = input.substringAfterLast(WEB_PREFIX)
                if (!webPayload.matches(payload)) return null
                val fields = payload.split('/')
                fields.first() + "/" + fields.drop(1).joinToString(",") { if (it == "x") "-1" else it }
            } else input.substringAfterLast(LEGACY_PREFIX)
            if (!value.matches(Regex("[0-9]{1,9}/-?[0-9]{1,4}(,-?[0-9]{1,4}){4}"))) return null
            val game = Duel(value.substringBefore('/').toInt(), value.substringAfter('/').split(',').map(String::toLong))
            if (game.rival.indices.any { game.rival[it] !in -1L until game.rounds[it].curve.zeroAtMs + 300 }) return null
            return game
        }
    }
}
