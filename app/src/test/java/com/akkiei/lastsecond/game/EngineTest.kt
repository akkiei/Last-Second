package com.akkiei.lastsecond.game

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class EngineTest {
    @Test fun manualAdvancePreservesTimingAndRejectsStrayTaps() {
        val game = GameEngine(0)
        game.frame(800)
        game.tap(5799)
        assertEquals(Rating.PERFECT, game.result?.rating)
        game.nextButton(5800)
        game.frame(15000)
        game.tap(15010)
        assertEquals(Phase.RESULT, game.phase)
        assertEquals(100, game.run.score)
        game.nextButton(15020)
        assertEquals(2, game.round.number)
        assertEquals(100, game.run.score)
    }

    @Test fun manualAdvanceDoesNotTrapFinalDailyOrClassicResults() {
        val daily = dailyEngine(0, DailyProgress(21001, 9))
        daily.acknowledge(0)
        daily.frame(3000)
        daily.tap(3100)
        daily.frame(4800)
        assertEquals(Phase.GAME_OVER, daily.phase)
        val classic = GameEngine(0)
        repeat(3) {
            val t = it * 30000L
            classic.acknowledge(t)
            classic.frame(t + 3000)
            classic.frame(t + 20000)
            classic.frame(t + 23000)
            if (it < 2) classic.nextButton(t + 24000)
        }
        assertEquals(Phase.GAME_OVER, classic.phase)
    }

    @Test fun boundariesAndDisplayAgree() {
        val cases = listOf(
            Triple(-1, Rating.LATE, "1 ms late"), Triple(0, Rating.PERFECT, "0.00"),
            Triple(39, Rating.PERFECT, "0.03"), Triple(40, Rating.AMAZING, "0.04"),
            Triple(109, Rating.AMAZING, "0.10"), Triple(110, Rating.GOOD, "0.11"),
            Triple(309, Rating.GOOD, "0.30"), Triple(310, Rating.SAFE, "0.31"),
            Triple(1009, Rating.SAFE, "1.00"), Triple(1010, Rating.EARLY, "1.01")
        )
        for ((ms, rating, label) in cases) {
            assertEquals(rating, judge(ms * 1000L))
            assertEquals(label, formatTime(ms * 1000L))
        }
        assertEquals("<1 ms late", formatTime(-500))
        assertEquals(Rating.PERFECT, judge(39_999))
        assertEquals("0.03", formatTime(39_999))
    }

    @Test fun combosCapAndReset() {
        var run = Run()
        for (points in listOf(100, 200, 300, 400, 400)) {
            val next = run.after(Rating.PERFECT)
            assertEquals(points, next.score - run.score)
            run = next
        }
        for ((rating, points) in mapOf(Rating.AMAZING to 60, Rating.GOOD to 30,
            Rating.SAFE to 10, Rating.EARLY to 0, Rating.LATE to 0)) {
            val broken = run.after(rating)
            assertEquals(points, broken.score - run.score)
            assertEquals(0, broken.combo)
            assertEquals(broken.score + 100, broken.after(Rating.PERFECT).score)
            assertEquals(if (rating == Rating.LATE) 2 else 3, broken.lives)
        }
    }

    @Test fun timerExamples() {
        val first = Stretch(2000, Speed.NORMAL)
        val freeze = TimeCurve(5000, listOf(first, Stretch(600, Speed.FROZEN)))
        assertEquals(3_000_000L, freeze.remainingUs(2599))
        for ((timer, zero) in listOf(TimeCurve(5000) to 5000L,
            TimeCurve(5000, listOf(first), Speed.HARD_FAST) to 4000L, freeze to 5600L)) {
            assertEquals(zero, timer.zeroAtMs)
            assertEquals(0L, timer.remainingUs(zero))
            assertTrue(timer.remainingUs(zero - 1) > 0)
            assertTrue(timer.remainingUs(zero + 1) < 0)
        }
    }

    @Test fun delayedFirstDownAndSkipGuard() {
        val game = GameEngine(0)
        game.tap(400)
        game.frame(799)
        assertEquals(Phase.READY, game.phase)
        game.frame(820)
        game.tap(819, 840)
        game.frame(5900)
        game.tap(5819, 5910)
        assertEquals(Result(1000L, Rating.PERFECT, 100), game.result)
        game.tap(5911)
        game.tap(6309)
        assertEquals(Phase.RESULT, game.phase)
        game.nextButton(6310)
        assertEquals(2, game.round.number)
        assertEquals(Run(100, 3, 1), game.run)
    }

    @Test fun interruptedRoundRestartsWithoutReroll() {
        val game = GameEngine(0)
        val original = game.round
        game.frame(800)
        game.resume(9000)
        game.frame(9800)
        assertSame(original, game.round)
        assertEquals(5_000_000L, game.remainingUs(9800))
        game.tap(14800)
        game.frame(16000)
        assertEquals(Phase.RESULT, game.phase)
        game.nextButton(16000)
        assertEquals(Phase.READY, game.phase)
        assertEquals(Run(100, 3, 1), game.run)
    }

    @Test fun lossesRequireButtonUntilGameOver() {
        val game = GameEngine(0)
        repeat(3) { index ->
            val start = index * 10000L + 800
            game.acknowledge(start - 800)
            game.frame(start)
            game.frame(start + 5299)
            assertEquals(Phase.RUNNING, game.phase)
            game.frame(start + 5300)
            assertEquals(Result(null, Rating.LATE, 0), game.result)
            assertEquals(2 - index, game.run.lives)
            game.frame(start + 8000)
            game.tap(start + 8100)
            if (index < 2) {
                assertEquals(Phase.RESULT, game.phase)
                game.nextButton(start + 9200)
            }
        }
        assertEquals(Phase.GAME_OVER, game.phase)
    }

    @Test fun speedAffectsScoreButGraceUsesRealTime() {
        fun stopped(elapsed: Long): Result {
            val game = GameEngine(0) {
                Round(13, Trick.SPEED_SHIFT, TimeCurve(5000,
                    listOf(Stretch(2000, Speed.NORMAL)), Speed.HARD_FAST))
            }
            game.frame(800)
            game.tap(800 + elapsed)
            return checkNotNull(game.result)
        }
        assertEquals(Rating.AMAZING, stopped(3973).rating)
        assertEquals(Rating.PERFECT, stopped(3974).rating)
        assertEquals(Result(-448500L, Rating.LATE, 0), stopped(4299))
        assertNull(stopped(4300).remainingUs)
    }

    @Test fun seededDifficultySimulation() {
        val picker = RoundPicker(Random(42))
        val replay = RoundPicker(Random(42))
        var previous: Round? = null
        var plain = 0
        val intro = listOf(Trick.PLAIN, Trick.PLAIN, Trick.BLACKOUT,
            Trick.SPEED_SHIFT, Trick.EGG_DROP, Trick.FAKEOUT)
        val discovered = mutableSetOf<Trick>()
        for (n in 1..10000) {
            val r = picker.next(previous)
            assertEquals(replay.next(previous), r)
            assertEquals(n, r.number)
            if (n <= intro.size) assertEquals(intro[n - 1], r.trick)
            if (n == 5) assertTrue(r.introduction)
            if (n <= 4) {
                assertEquals(5000L, r.curve.startMs)
            } else {
                if (r.boss == null) assertNotEquals(previous?.trick, r.trick)
                val duration = when {
                    r.trick.family != Family.CONTACT -> 3000L..5000L
                    r.hard -> 1500L..2200L
                    else -> 2300L..3400L
                }
                assertTrue(r.curve.startMs in duration)
                if (r.trick == Trick.PLAIN) plain++
            }
            if (r.hard) assertTrue(n >= 13 && r.trick != Trick.PLAIN)
            if (n >= 13 && r.trick != Trick.PLAIN && r.trick in discovered) assertTrue(r.hard)
            discovered += r.trick
            if (r.trick == Trick.SPEED_SHIFT) {
                assertTrue(r.curve.startMs - r.curve.stretches.single().durationMs >= 1500)
                val speeds = if (r.hard) listOf(Speed.HARD_FAST, Speed.HARD_SLOW)
                    else listOf(Speed.FAST, Speed.SLOW)
                assertTrue(r.curve.finalSpeed in speeds)
            }
            assertTrue(r.curve.remainingUs(r.curve.zeroAtMs) <= 0)
            assertTrue(r.curve.remainingUs(r.curve.zeroAtMs - 1) > 0)
            previous = r
        }
        assertTrue(discovered.containsAll(Trick.challenges))
        assertTrue(plain in 1200..1400)
    }
}
