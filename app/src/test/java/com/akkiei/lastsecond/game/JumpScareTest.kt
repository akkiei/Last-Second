package com.akkiei.lastsecond.game

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class JumpScareTest {
    @Test fun randomScaresLeaveTimeToRecoverAndPreserveScoring() {
        val scares = JumpScares(Random(12))
        val rng = Random(25)
        var last = 2
        var count = 0
        for (n in 1..500) {
            val base = buildRound(Trick.SPEED_SHIFT, n, true, rng)
            val round = scares.decorate(base)
            assertEquals(base, round.copy(ghost = null))
            val cue = round.ghost ?: continue
            assertTrue(n - last >= 4)
            assertTrue(cue.atMs >= 700)
            assertTrue(cue.atMs + cue.duration <= round.curve.zeroAtMs - 550)
            last = n
            count++
        }
        assertTrue(count in 40..110)
    }

    @Test fun practiceRetriesChangePositionAndKeepTheSameTimer() {
        val scares = JumpScares(Random(7))
        val practice = Round(1, Trick.PLAIN, TimeCurve(4000), practice = true)
        val cues = List(100) {
            val round = scares.schedule(practice)
            assertEquals(practice, round.copy(ghost = null))
            checkNotNull(round.ghost)
        }
        assertEquals(GhostSpot.entries.toSet(), cues.map { it.spot }.toSet())
        assertEquals(ScareVisual.entries.toSet(), cues.map { it.visual }.toSet())
        assertEquals(ScareSound.entries.toSet(), cues.map { it.sound }.toSet())
        assertTrue(cues.zipWithNext().all { (a, b) ->
            a.spot != b.spot && a.visual != b.visual && a.sound != b.sound
        })
        assertTrue(cues.map { it.atMs }.distinct().size > 1)
    }

    @Test fun skipsLessonsBossesAndNonTimerRounds() {
        val scares = JumpScares(Random(33))
        for (n in 6..150) {
            val base = Round(n, Trick.PLAIN, TimeCurve(4000))
            assertNull(scares.decorate(base.copy(introduction = true)).ghost)
            assertNull(scares.decorate(base.copy(boss = Boss.entries.first())).ghost)
            for (t in listOf(Trick.BLACKOUT, Trick.FAKEOUT, Trick.FUSE, Trick.EGG_DROP))
                assertNull(scares.decorate(base.copy(trick = t)).ghost)
        }
    }

    @Test fun singleCueOnCrossingAndNoDelayedFeedbackAfterFrameStall() {
        val cue = JumpScare(1500, GhostSpot.HIGH_LEFT, ScareVisual.WRAITH, ScareSound.WAIL)
        assertFalse(cue.visible(1499))
        assertTrue(cue.visible(1500))
        assertTrue(cue.starts(1490, 1507))
        assertTrue(cue.starts(1490, 1580))
        assertFalse(cue.starts(1490, 1581))
        for (frameMs in listOf(8L, 16L, 33L)) {
            val frames = 0L..2000L step frameMs
            assertEquals(1, frames.count { cue.starts(it - frameMs, it) })
        }
        assertFalse(cue.starts(1507, 1524))
        assertFalse(cue.starts(1490, 1900))
        assertFalse(cue.visible(1920))
    }
}
