package com.akkiei.lastsecond.game

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class DuelTest {
    @Test fun identicalRoundsAndScoresOnAnotherPhone() {
        for (seed in 1..100) {
            var first = Duel(seed)
            for (round in first.rounds) first = first.record(round.curve.zeroAtMs-1)
            val next = checkNotNull(Duel.parse(first.link()))
            assertEquals(first.rounds, next.rounds)
            assertEquals(500, next.score(next.rival))
            assertEquals(first.rematch(), next)
            assertEquals(5, next.rounds.distinctBy { it.trick }.size)
            assertTrue(next.rounds.all { it.practice && it.ghost == null })
        }
    }

    @Test fun invitationWorksFromChatBrowserAndOlderBuilds() {
        val duel = Duel(42, taps = listOf(500L, 320L, -1L, 1750L, 880L))
        val url = "https://akkiei.github.io/Last-Second/duel.html#v1/42/500/320/x/1750/880"
        assertEquals(url, duel.link())
        for (input in listOf(url, "Beat me!\n$url", "lastsecond://duel/v1/42/500,320,-1,1750,880",
            "42/500,320,-1,1750,880")) assertEquals(duel.rematch(), Duel.parse(input))
        for (bad in listOf(url + "/1", url.replace("/x/", "/xx/"), url.replace("500/", "9999/"),
            url.replace("#v1/", "#v2/"), url.replace("akkiei", "other"))) assertNull(Duel.parse(bad))
    }

    @Test fun noTapAndLateDoNotEarnPoints() {
        val game = Duel(754)
        assertEquals(0,game.points(0,-1))
        assertEquals(0,game.points(1,game.rounds[1].curve.zeroAtMs+1))
        for (bad in listOf("1/2,3", "1/-2,1,2,3,4", "1/9999,1,2,3,4", "1/0,0,0,0,0,0","1".repeat(600)))
            assertNull(Duel.parse(bad))
    }

    @Test fun repeatedMissesEaseOnlyUnrankedClassic() {
        val skill = Mastery(5, 0, recent="ELLLL")
        val state = CollectionState(Trick.challenges.associateWith { skill })
        assertTrue(state.tip()!!.contains("4 of your last 5"))
        for (adaptive in listOf(true,false)) {
            val deck = RoundPicker(Random(8),state,adaptive=adaptive)
            val r = deck.next(Round(15, Trick.PLAIN, TimeCurve(5000)))
            assertEquals(adaptive, r.assisted)
            assertEquals(!adaptive, r.hard)
            if (adaptive) assertEquals(2200L,r.readyMs)
            var m = skill
            repeat(6) { m = m.after(r,Result(0L,Rating.PERFECT,100)) }
            assertTrue(m.readyForHard)
            assertEquals("SSSSSS",m.recent)
        }
    }
}
