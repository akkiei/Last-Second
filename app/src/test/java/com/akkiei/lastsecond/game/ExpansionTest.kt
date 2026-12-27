package com.akkiei.lastsecond.game

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class ExpansionTest {
    private val rng = Random(417)
    private fun all(hard: Boolean) = Trick.challenges.map { buildRound(it,15,hard,rng) } +
        Boss.entries.map { buildRound(it.main,20,hard,rng,it) }

    @Test fun allMechanicsHavePlayableZeroAndOneTapResolution() {
        assertEquals(43, Trick.challenges.size)
        assertEquals(10, Boss.entries.size)
        assertEquals(setOf(5),Trick.challenges.filterNot { it.family == Family.CONTACT }.groupingBy { it.family }.eachCount().values.toSet())
        for (hard in listOf(false,true)) for (r in all(hard)) {
            val g = GameEngine(0) { r.copy(introduction=true) }
            g.frame(100000)
            g.tap(100001)
            assertEquals(Phase.INTRO,g.phase)
            g.acknowledge(110000)
            g.frame(110800)
            val zero = r.curve.zeroAtMs
            var previous = Long.MAX_VALUE
            for (ms in 0L..zero+1) {
                val us = r.curve.remainingUs(ms)
                assertTrue(r.key,us <= previous)
                previous = us
            }
            g.tap(110800 + zero - 1)
            assertEquals(r.key, Rating.PERFECT, g.result?.rating)
            assertEquals(if (r.boss == null) 100 else 200, g.run.score)
            g.tap(110800 + zero)
            assertEquals(3,g.run.lives)
            val late = GameEngine(0) { r }
            late.frame(800)
            late.tap(801 + zero)
            assertEquals(r.key,2,late.run.lives)
            assertEquals(Rating.LATE,late.result?.rating)
        }
    }

    @Test fun contactGapClosesOnlyAtZero() {
        val contact = Trick.challenges.filter { it.family == Family.CONTACT }
        assertEquals(13, contact.size)
        for (t in contact) for (hard in listOf(false, true)) {
            val curve = buildRound(t, 15, hard, rng).curve
            var previous = 0f
            for (ms in 0L until curve.zeroAtMs) {
                val closed = t.contactProgress(1 - curve.remainingUs(ms)/(1000f * curve.startMs))
                assertTrue(closed >= previous && closed < 1f)
                previous = closed
            }
            assertEquals(1f, t.contactProgress(1f), 0f)
        }
    }

    @Test fun targetFaceAndZoneBoundaries() {
        val t = Round(8, Trick.TARGET_TIME,TimeCurve(4000),targetMs=2000)
        assertEquals("6.00", t.face(4_000_000))
        assertEquals("2.02", t.face(20_000))
        assertEquals("2.00", t.face(0))
        assertEquals("LATE",t.face(-1))
        val reverse = buildRound(Trick.REVERSE,9,false,rng)
        assertEquals("0.00",reverse.face(5_000_000))
        assertEquals("4.98",reverse.face(20_000))
        assertEquals("5.00",reverse.face(0))
        val zone = t.copy(trick=Trick.SWEET_SPOT)
        assertEquals(Rating.EARLY, zone.classify(550001))
        assertEquals(Rating.SAFE, zone.classify(550000))
        assertEquals(Rating.LATE, zone.classify(-1))
        assertEquals(Rating.PERFECT, zone.classify(39000))
    }

    @Test fun rampRateFreezeBlinkAndDecoys() {
        fun time(t: Trick) = buildRound(t,1,false,rng).curve
        assertTrue(time(Trick.ACCELERATION).remainingUs(2500) > 2_500_000)
        assertTrue(time(Trick.SLOW_MOTION).remainingUs(2500) < 2_500_000)
        val freeze = time(Trick.FREEZE)
        val at = freeze.stretches.first().durationMs
        assertEquals(freeze.remainingUs(at),freeze.remainingUs(at+400))
        val blink = buildRound(Trick.BLINK,3,false,rng)
        assertTrue(blink.hidden(4_200_000))
        assertFalse(blink.hidden(200_000))
        val shell = buildRound(Trick.SHELL_GAME,3,false,rng)
        assertEquals("0.12",shell.face(120000))
        val missing = buildRound(Trick.MISSING_DIGITS,3,false,rng)
        assertEquals("0.??",missing.face(750000))
    }

    @Test fun collectionProgressesAcrossShortRunsWithoutRepeatingOpener() {
        var state = CollectionState()
        repeat(18) {
            val picker = RoundPicker(rng,state,100)
            val first = picker.next()
            var round = first
            val records = state.records.toMutableMap()
            repeat(9) {
                round = picker.next(round)
                if (round.number == 2 && state.discovered > 0) assertNotEquals(state.opener,round.trick)
                if (round.number == 10) {
                    val boss = checkNotNull(round.boss)
                    assertTrue(records.keys.containsAll(listOf(boss.main,boss.modifier)))
                    assertTrue(round.introduction)
                } else if (round.trick != Trick.PLAIN) {
                    if (round.trick !in records) assertTrue(round.introduction)
                    records[round.trick] = (records[round.trick] ?: Mastery()).after(round,Result(0,Rating.PERFECT,100))
                }
            }
            state = picker.progress(records)
        }
        assertEquals(43,state.discovered)
        assertEquals(129,state.stars)
    }

    @Test fun experiencedPlayersGetVarietyAndReminders() {
        val known = Trick.challenges.associateWith { Mastery(4, 2, 70000, true) }
        val picker = RoundPicker(rng, CollectionState(known, lastDay=4), 4)
        val history = mutableListOf<Trick>()
        var previous: Round? = null
        repeat(500) {
            val r = picker.next(previous)
            if (r.boss == null && r.trick != Trick.PLAIN) {
                assertFalse(r.trick in history.takeLast(8))
                assertNotEquals(history.lastOrNull()?.family,r.trick.family)
                assertFalse(r.introduction)
                assertEquals(800L,r.readyMs)
            }
            if (r.trick != Trick.PLAIN) history.add(r.trick)
            previous = r
        }
        val reminder = RoundPicker(rng,CollectionState(known,lastDay=1),12)
        assertEquals(1500L,reminder.next(reminder.next()).readyMs)
    }

    @Test fun masteryOnlyImproves() {
        val r = buildRound(Trick.RADAR,4,false,rng)
        var m = Mastery()
        for ((i, us) in listOf(170000L, 80000L, 32000L).withIndex()) {
            m = m.after(r,Result(us,judge(us),0))
            assertEquals(i+1,m.stars)
        }
        m = m.after(r,Result(null,Rating.LATE,0))
        assertEquals(3,m.stars)
        assertEquals(32000L,m.bestUs)
        assertEquals(4,m.attempts)
    }
}
