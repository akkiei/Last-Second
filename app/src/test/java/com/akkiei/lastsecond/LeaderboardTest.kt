package com.akkiei.lastsecond

import com.akkiei.lastsecond.game.*
import org.junit.Assert.*
import org.junit.Test

class LeaderboardTest {
    private var player: String? = "A"
    private val sent = mutableListOf<Long>()
    private val board = object : ClassicBoard {
        override fun player(reply: (String?) -> Unit) = reply(player)
        override fun submit(points: Long) { sent += points }
        override suspend fun open(weekly: Boolean) = true
    }
    private val completed = Play(Round(6, Trick.PLAIN, TimeCurve(5000)), Phase.GAME_OVER,
        Run(score = 230, lives = 0), null, 1, 1, 14000, false)

    @Test fun submitsEachRunOnceRegardlessOfDeviceRecord() {
        val run = RankedRun(board)
        run.finish(board, completed)
        run.finish(board, completed)
        RankedRun(board).finish(board, completed.copy(run = Run(score = 0, lives = 0)))
        assertEquals(listOf(230L, 0L), sent)
    }

    @Test fun guestsAndSwitchedAccountsNeverInheritScores() {
        val first = RankedRun(board)
        player = "B"
        first.finish(board, completed)
        val second = RankedRun(board)
        player = null
        second.finish(board, completed)
        val guest = RankedRun(board)
        player = "A"
        guest.finish(board, completed)
        assertTrue(sent.isEmpty())
    }

    @Test fun excludesUnfinishedAndOtherModes() {
        for (play in listOf(completed.copy(dailyDay = 20000L), completed.copy(continued = true),
            completed.copy(round = completed.round.copy(practice = true)),
            completed.copy(phase = Phase.RUNNING))) {
            RankedRun(board).finish(board, play)
        }
        assertTrue(sent.isEmpty())
    }
}
