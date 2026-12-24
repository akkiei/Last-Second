package com.akashshukla.lastsecond.game

import org.junit.Assert.assertEquals
import org.junit.Test

class FaceTest {
    @Test fun labelsTruncateAndOnlyRealTimerSignalsLate() {
        val r = Round(6, Trick.FAKEOUT, TimeCurve(5000), realSlot = 1)
        for (ms in 0L..5000L) assertEquals(formatTime(ms * 1000), r.face(ms * 1000))
        assertEquals("0.00", r.face(0))
        assertEquals("LATE", r.face(-1))
        assertEquals("0.00", r.face(-1, 0))
        assertEquals("0.00", r.face(-1, 2))
    }

    @Test fun blackoutNeverSignalsZeroDuringGrace() {
        val dark = Round(4, Trick.BLACKOUT, TimeCurve(5000))
        assertEquals("2.00", dark.face(2_000_001))
        for (t in listOf(2_000_000L, 0L, -1L, -299_000L)) assertEquals("?.??", dark.face(t))
    }
}
