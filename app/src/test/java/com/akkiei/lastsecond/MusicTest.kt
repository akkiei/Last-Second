package com.akkiei.lastsecond

import com.akkiei.lastsecond.game.*
import com.akkiei.lastsecond.game.Run
import org.junit.Assert.*
import org.junit.Test

class MusicTest {
    private val play = Play(Round(1, Trick.PLAIN, TimeCurve(5000)), Phase.RUNNING,
        Run(), null, 0, 0, null, false)

    @Test fun levelsFollowTheRoundInsteadOfChangingTheTimer() {
        val home = musicLevel(null, 0)
        val regular = musicLevel(play, 2_000_001)
        val ending = musicLevel(play, 2_000_000)
        assertTrue(home > regular && regular > ending && ending > 0f)
        assertEquals(ending, musicLevel(play, -1000))
        assertEquals(home, musicLevel(play.copy(phase = Phase.GAME_OVER), 0L))
        assertTrue(musicLevel(play.copy(phase = Phase.RESULT), 0L) < regular)
    }

    @Test fun blackoutAndItsBossesStayQuiet() {
        for (boss in listOf(null, Boss.BLIND_RUSH, Boss.FROZEN_DARKNESS)) {
            val dark = play.copy(round = play.round.copy(trick = Trick.BLACKOUT, boss = boss))
            assertEquals(0f, musicLevel(dark, 5_000_000L))
            assertEquals(0f, musicLevel(dark.copy(phase = Phase.READY), 0L))
            assertTrue(musicLevel(dark.copy(phase = Phase.RESULT), 0L) > 0f)
        }
    }
}
