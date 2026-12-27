package com.akkiei.lastsecond

import org.junit.Assert.*
import org.junit.Test

class ClassicResultTest {
    @Test fun topTenPersistsTiesAndDiscardsLowerScores() {
        var saved: String? = null
        for (score in 1..12) saved = ClassicResult(score, 5, 1, false).insertInto(saved)
        saved = ClassicResult(12, 8, 2, false).insertInto(saved)
        val rows = ClassicResult.decode(saved)
        assertEquals(listOf(12,12,11,10,9,8,7,6,5,4), rows.map { it.score })
        assertEquals(8, rows.first().rounds)
    }

    @Test fun continuedRunReplacesOnlyItsOwnFinish() {
        val initial = ClassicResult(90, 6, 1, false)
        val saved = initial.insertInto(initial.insertInto(null))
        val final = ClassicResult(120, 7, 1, true)
        assertEquals(listOf(final, initial), ClassicResult.decode(final.insertInto(saved, initial)))
    }

    @Test fun ignoresMissingAndMalformedHistory() {
        assertTrue(ClassicResult.decode(null).isEmpty())
        assertEquals(listOf(ClassicResult(0,3,0,false)), ClassicResult.decode("bad;0,3,0,false;5,3,7,true"))
    }
}
