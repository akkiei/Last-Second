package com.akkiei.lastsecond

import com.akkiei.lastsecond.game.*
import com.akkiei.lastsecond.game.Result
import org.junit.Assert.assertEquals
import org.junit.Test

class OutcomeStyleTest {
    @Test fun classificationsUseExactTimingRatherThanRoundedDisplay() {
        val cases = mapOf(
            1_010_000L to OutcomeStyle.EARLY, 1_009_999L to OutcomeStyle.SAFE,
            309_999L to OutcomeStyle.GOOD, 109_999L to OutcomeStyle.AMAZING,
            39_999L to OutcomeStyle.PERFECT, 1L to OutcomeStyle.PERFECT,
            0L to OutcomeStyle.EXACT, -1L to OutcomeStyle.CLOSE,
            -20_000L to OutcomeStyle.CLOSE, -20_001L to OutcomeStyle.LATE,
            null to OutcomeStyle.TIMEOUT
        )
        cases.forEach { (time, expected) ->
            val rating = time?.let(::judge) ?: Rating.LATE
            assertEquals(expected, Result(time, rating, rating.points).outcomeStyle())
        }
        assertEquals(9, OutcomeStyle.entries.map { it.background }.distinct().size)
    }

    @Test fun sweetSpotHonorsItsOwnEarlyLimit() {
        val r = Round(1, Trick.SWEET_SPOT, TimeCurve(5000))
        val us = 600_000L
        assertEquals(OutcomeStyle.EARLY, Result(us, r.classify(us), 0).outcomeStyle())
    }
}
