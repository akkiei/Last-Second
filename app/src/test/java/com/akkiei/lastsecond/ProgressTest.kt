package com.akkiei.lastsecond

import androidx.datastore.preferences.core.*
import com.akkiei.lastsecond.game.*
import org.junit.Assert.*
import org.junit.Test

class ProgressTest {
    @Test fun masteryReadsLegacyRowsAndStoresRecentAttempts() {
        val key = stringSetPreferencesKey("challenge_records")
        val prefs = mutablePreferencesOf(key to setOf("FOG|5|2|42000|true"))
        val old = prefs.progress().records.getValue(Trick.FOG)
        assertEquals(Mastery(5,2,42000,true), old)
        val updated = old.copy(recent = "ELS")
        prefs.writeProgress(CollectionState(mapOf(Trick.FOG to updated)))
        assertEquals(updated, prefs.progress().records[Trick.FOG])
        assertEquals(4L, monday(10))
        assertEquals(11L, monday(11))
    }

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
