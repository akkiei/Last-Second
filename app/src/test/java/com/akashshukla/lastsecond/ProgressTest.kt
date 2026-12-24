package com.akashshukla.lastsecond

import androidx.datastore.preferences.core.*
import com.akashshukla.lastsecond.game.*
import org.junit.Assert.*
import org.junit.Test

class ProgressTest {
    @Test fun upgradeKeepsExistingRecordsAndRestoresAllChallengeData() {
        val high = intPreferencesKey("high")
        val closest = longPreferencesKey("close")
        val sound = booleanPreferencesKey("sound")
        val prefs = mutablePreferencesOf(high to 123, closest to 45000L, sound to false)
        assertEquals(CollectionState(),prefs.progress())
        val state = CollectionState(
            Trick.challenges.associateWith { Mastery(5,2,64000,true) },
            listOf(Trick.FOG,Trick.FUSE),Trick.FOG,21001,listOf(Trick.RADAR),Boss.CHAOS)
        prefs.writeProgress(state)
        assertEquals(state,prefs.progress())
        assertEquals(123,prefs[high])
        assertEquals(45000L,prefs[closest])
        assertEquals(false,prefs[sound])
    }
}
