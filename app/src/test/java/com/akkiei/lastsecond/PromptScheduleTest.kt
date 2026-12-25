package com.akkiei.lastsecond

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PromptScheduleTest {
    @Test fun promptsAreSpacedOutAndThenStop() {
        var schedule = PromptSchedule()
        val promptedAt = mutableListOf<Int>()
        for (run in 1..200) {
            schedule = schedule.afterRun()
            if (schedule.due) {
                promptedAt += run
                schedule = schedule.afterPrompt()
            }
        }
        assertEquals(listOf(3, 10, 25), promptedAt)
    }

    @Test fun longSessionDoesNotCausePromptsBackToBack() {
        val schedule = PromptSchedule(runs = 50).afterPrompt()
        assertFalse(schedule.due)
    }
}
