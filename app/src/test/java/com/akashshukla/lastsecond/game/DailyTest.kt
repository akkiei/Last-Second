package com.akashshukla.lastsecond.game

import org.junit.Assert.*
import org.junit.Test

class DailyTest {
    @Test fun calendarIsStableAndVaried() {
        for (day in 20000L..20365L) {
            val rounds = dailyRounds(day)
            assertEquals(rounds, dailyRounds(day))
            assertNotEquals(rounds, dailyRounds(day + 1))
            assertEquals(10, rounds.map { it.trick }.distinct().size)
            assertTrue(rounds.zipWithNext().none { (a,b) -> a.trick.family == b.trick.family })
            assertEquals((8..10).toList(), rounds.filter { it.hard }.map { it.number })
        }
    }

    private var now = 0L
    private fun GameEngine.play(timeout: Boolean = false) {
        acknowledge(now)
        now += round.readyMs
        frame(now)
        now += round.curve.zeroAtMs
        if (timeout) frame(now + 300) else tap(now - 1)
        assertEquals(if (timeout) Rating.LATE else Rating.PERFECT, result?.rating)
        now += 1600
        frame(now)
        if (phase == Phase.RESULT) nextButton(now)
    }

    @Test fun resumeAndFinish() {
        val first = dailyEngine(now, DailyProgress(21000))
        repeat(4) { first.play() }
        val summary = DailyProgress(21000,4,first.run,first.perfects,first.bestCombo,first.closestUs)
        val second = dailyEngine(now, DailyProgress.decode(summary.encode())!!)
        assertEquals(first.round, second.round)
        repeat(6) { second.play() }
        assertEquals(10, second.perfects)
        assertEquals(3400, second.run.score)
        assertEquals(Phase.GAME_OVER, second.phase)
        assertFalse(second.canContinue)
        assertTrue(runCatching { dailyEngine(now, second.checkpoint()) }.isFailure)
        assertNull(DailyProgress.decode("corrupt"))
    }

    @Test fun dailyLossAndFinalTimeoutEndCleanly() {
        for (completed in listOf(0,9)) {
            val game = dailyEngine(now, DailyProgress(21001,completed))
            repeat(if (completed == 0) 3 else 1) { game.play(true) }
            assertEquals(Phase.GAME_OVER, game.phase)
            assertTrue(game.checkpoint().finished)
            assertFalse(game.canContinue)
        }
    }

    @Test fun classicContinueOnce() {
        val game = GameEngine(now)
        repeat(3) { game.play() }
        repeat(3) { game.play(true) }
        assertTrue(game.canContinue)
        val score = game.run.score
        game.revive(now)
        assertEquals(Run(score,1,0), game.run)
        assertEquals(7,game.round.number)
        game.play(true)
        game.revive(now)
        assertEquals(Phase.GAME_OVER, game.phase)
        assertFalse(game.canContinue)
    }

    @Test fun rewardRequiresBothCallbacksOnce() {
        var count = 0
        ContinueGate { count++ }.apply { dismiss(); reward(); reward(); dismiss() }
        ContinueGate { count++ }.apply { reward(); dismiss(); dismiss() }
        ContinueGate { count++ }.apply { dismiss() }
        ContinueGate { count++ }.apply { reward() }
        ContinueGate { count++ }.apply { fail(); dismiss(); reward() }
        assertEquals(2,count)
    }
}
