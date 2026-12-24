package com.akashshukla.lastsecond

import com.akashshukla.lastsecond.game.*
import com.akashshukla.lastsecond.telemetry.*
import org.junit.Assert.*
import org.junit.Test

class TelemetryTest {
    @Test fun lossesAndAccuracyExcludeExitsAndCountTimeoutsOnce() {
        val rows = listOf("EARLY", "PERFECT", "GOOD", "LATE", "TIMEOUT", "EXIT")
            .map { Observation("BLACKOUT", "STANDARD", 4, it) }
        val stats = breakdown(rows, false).single()
        assertEquals(5, stats.attempts)
        assertEquals(2, stats.losses)
        assertEquals("40%", stats.percent(stats.precise))
        assertEquals(1, stats.count("EARLY"))
        assertEquals("—", breakdown(rows.takeLast(1), false).single().percent(0))
    }

    @Test fun hardAndStandardAreSeparateAndRoundsSortNumerically() {
        val rows = listOf(Observation("FAKEOUT", "HARD", 14, "TIMEOUT"),
            Observation("FAKEOUT", "STANDARD", 6, "GOOD"))
        assertEquals(listOf(1, 0), breakdown(rows, false).map { it.losses })
        assertEquals(listOf("Round 6", "Round 14"), breakdown(rows, true).map { it.label })
    }

    @Test fun eventTimeAndRestartsBelongToOneRoundOnly() {
        val game = GameEngine(0)
        val recorder = Recorder(3)
        game.frame(800)
        game.resume(1000)
        recorder.restart()
        game.frame(1800)
        game.tap(6798, 6855)
        val first = recorder.snapshot(game, Settings())
        assertEquals(4998L, first.tapMs)
        assertEquals(57L, first.delayMs)
        assertEquals(2000L, first.remainingUs)
        assertEquals("PERFECT", first.outcome)
        assertEquals(1, first.restarts)
        game.frame(8100)
        game.frame(8900)
        game.frame(14200)
        val second = recorder.snapshot(game, Settings())
        assertEquals(first.runId, second.runId)
        assertEquals("TIMEOUT", second.outcome)
        assertNull(second.remainingUs)
        assertNull(second.tapMs)
        assertNull(second.delayMs)
        assertEquals(0, second.restarts)
        assertEquals(2, second.lives)
        game.nextButton(15000)
        assertEquals("EXIT", recorder.snapshot(game, Settings()).outcome)
    }
}
