package com.akkiei.lastsecond

import com.akkiei.lastsecond.game.AdSchedule
import org.junit.Assert.*
import org.junit.Test

class ClosedTestingTest {
    @Test fun backoffIsBoundedAndCanRecoverAfterBackgrounding() {
        var schedule = AdSchedule()
        assertEquals(0L, schedule.waitMs(42))
        for (wait in listOf(30_000L, 120_000L, 300_000L, 300_000L)) {
            val now = schedule.dueAt + 100
            schedule = schedule.failed(now)
            assertEquals(wait, schedule.waitMs(now))
            assertEquals(1L, schedule.waitMs(now + wait - 1))
            assertEquals(0L, schedule.waitMs(now + wait + 1))
        }
    }

    @Test fun staleRewardCannotBeShown() {
        assertTrue(AdSchedule.fresh(100, 100 + AdSchedule.MAX_AGE_MS - 1))
        assertFalse(AdSchedule.fresh(100, 100 + AdSchedule.MAX_AGE_MS))
        assertFalse(AdSchedule.fresh(100, 99))
    }

    @Test fun feedbackIncludesOnlyAnsweredItems() {
        assertNull(TesterFeedback(challenge = "BLACKOUT").message("test"))
        assertEquals("Last Second test\nWorld rankings — Only without sign-in",
            TesterFeedback(challenge = "BLACKOUT", rankings = "Only without sign-in").message("test"))
        assertEquals("Last Second test\nBLACKOUT — Unclear\nOptional ad for one life — Worth it",
            TesterFeedback("BLACKOUT", "Unclear", extraLife = "Worth it").message("test"))
    }
}
