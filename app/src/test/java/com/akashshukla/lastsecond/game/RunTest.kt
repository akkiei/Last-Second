package com.akashshukla.lastsecond.game

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class RunTest {
    @Test fun recordStatsExcludeLateTapsAndSurviveGameOver() {
        val game = GameEngine(0) { Round((it?.number ?: 0) + 1, Trick.PLAIN, TimeCurve(5000)) }
        for ((index, remaining) in listOf(12, 2, -1, -2, -3).withIndex()) {
            val start = index * 8000L + 800
            game.frame(start)
            game.tap(start + 5000 - remaining)
            game.tap(start + 5010)
            game.frame(start + 7200)
            game.nextButton(start + 7200)
        }
        assertEquals(Phase.GAME_OVER, game.phase)
        assertEquals(Run(300, 0, 0), game.run)
        assertEquals(2, game.bestCombo)
        assertEquals(2, game.perfects)
        assertEquals(2000L, game.closestUs)
    }

    @Test fun hiddenAndShiftSignalsFollowTimer() {
        for (number in listOf(4, 13)) {
            val r = Round(number, Trick.BLACKOUT, TimeCurve(5000))
            val boundary = if (number == 4) 2_000_000L else 2_800_000L
            assertFalse(r.hidden(boundary + 1))
            assertTrue(r.hidden(boundary))
            assertTrue(r.hidden(-1))
        }
        val shift = Round(5, Trick.SPEED_SHIFT, TimeCurve(5000,
            listOf(Stretch(2500, Speed.NORMAL)), Speed.FAST))
        assertFalse(shift.shifted(2_501_000))
        assertTrue(shift.shifted(2_500_000))
    }

    @Test fun decoysStopWithoutEndingTheRound() {
        val picker = RoundPicker(Random(7))
        var last = -1
        var round = picker.next()
        var checked = 0
        repeat(1000) {
            if (round.trick == Trick.FAKEOUT) {
                assertNotEquals(last, round.realSlot)
                assertTrue(round.realSlot in 0..round.decoys)
                assertEquals(if (round.hard) 4 else 2, round.decoys)
                assertEquals(100_000L, round.displayUs(round.realSlot, 100_000))
                assertTrue((0..round.decoys).any { round.displayUs(it, 100_000) == 0L })
                assertTrue((0..round.decoys).all { round.displayUs(it, -500_000) >= 0L })
                last = round.realSlot
                checked++
            }
            round = picker.next(round)
        }
        assertTrue(checked > 100)
    }

    @Test fun sameEventTimeScoresEquallyAtDifferentRefreshRates() {
        for (hz in listOf(60, 90, 120)) {
            val game = GameEngine(0)
            game.frame(800)
            for (i in 1..(hz * 5)) game.frame(800 + i * 1000L / hz)
            game.tap(5775, 5805)
            assertEquals(Result(25000L, Rating.PERFECT, 100), game.result)
        }
    }
}
