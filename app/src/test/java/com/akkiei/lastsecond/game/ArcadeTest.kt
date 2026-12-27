package com.akkiei.lastsecond.game

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class ArcadeTest {
    private val hit = Result(30000, Rating.PERFECT, 100)
    private val late = Result(-90000, Rating.LATE, 0)
    private val timeout = Result(null, Rating.LATE, 0)

    @Test fun timingExcludesTimeoutFromErrorButCountsItForAccuracy() {
        val data = Timing().add(hit).add(late).add(timeout)
        assertEquals(33, data.accuracy)
        assertEquals(60000L, data.average)
        assertEquals(30000L, data.closestUs)
        assertEquals("Late", data.tendency)
        assertEquals("Human Stopwatch", Timing().add(hit).rating)
        assertEquals("No rating", Timing().add(timeout).rating)
        assertNull(Timing().add(timeout).average)
        assertEquals("Balanced", Timing().add(hit).add(late.copy(remainingUs = -30000)).tendency)
    }

    @Test fun dailySurvivesNewAndOldCheckpoints() {
        val old = DailyProgress.decode("21000|1|10|3|0|0|0|500000")!!
        assertEquals(0, old.timing.rounds)
        val game = dailyEngine(0, old)
        game.acknowledge(0)
        game.frame(1000)
        game.tap(1000 + game.round.curve.zeroAtMs - 30)
        val saved = game.checkpoint()
        assertEquals(1, saved.timing.rounds)
        assertEquals(saved, DailyProgress.decode(saved.encode()))
        assertEquals(saved.timing, dailyEngine(5000, saved).timing)
    }

    @Test fun passSkipsEliminatedPlayersAndKeepsSeparateReports() {
        var game = Arcade(Mode.BOMB, List(3) { Seat() })
        game = game.after(hit).after(late).after(hit)
        assertEquals(0, game.current)
        assertTrue(game.players[1].out)
        game = game.after(hit)
        assertEquals(2, game.current)
        game = game.after(timeout)
        assertTrue(game.done)
        assertEquals(0, game.current)
        assertEquals(200, game.player.points)
        assertEquals(2, game.player.timing.rounds)
        assertEquals(1, game.players[2].timing.misses)
        assertThrows(IllegalStateException::class.java) { game.after(hit) }
    }

    @Test fun horrorModesEndOnTwoMissesOrSixTurns() {
        for (mode in listOf(Mode.HAUNTED, Mode.WATCHER)) {
            assertTrue(Arcade(mode).after(late).after(timeout).done)
            var game = Arcade(mode)
            repeat(6) { i ->
                assertFalse(game.done)
                val round = game.round(Random(i))
                assertTrue(round.practice)
                if (mode == Mode.WATCHER) {
                    assertNull(round.ghost)
                    assertTrue(game.hiddenMs < round.curve.startMs)
                } else assertTrue(round.ghost!!.atMs in 1 until round.curve.zeroAtMs)
                game = game.after(hit)
            }
            assertTrue(game.done)
            assertEquals(600, game.player.points)
        }
    }

    @Test fun duelAndRewardKeepAllAttempts() {
        val duel = Duel(123)
        val finished = duel.copy(taps = duel.rounds.map { it.curve.zeroAtMs - 10 })
        assertEquals(100, finished.timing().accuracy)
        val engine = GameEngine(0) { Round((it?.number ?: 0)+1, Trick.PLAIN, TimeCurve(1000)) }
        repeat(3) { i ->
            val t = i * 4000L
            engine.frame(t+800)
            engine.frame(t+2100)
            engine.nextButton(t+3600)
            engine.frame(t+4000)
        }
        assertTrue(engine.canContinue)
        engine.revive(12000)
        engine.frame(12800)
        engine.tap(13790)
        assertEquals(4, engine.timing.rounds)
        assertEquals(25, engine.timing.accuracy)
    }
}
