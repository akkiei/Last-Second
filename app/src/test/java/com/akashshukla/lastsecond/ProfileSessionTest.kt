package com.akashshukla.lastsecond

import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileSessionTest {
    private val requests = mutableListOf<Boolean>()
    private val callbacks = mutableListOf<(Boolean) -> Unit>()
    private val profile = ProfileSession { interactive, finish ->
        requests += interactive
        callbacks += finish
    }

    @Test fun existingProfileNeedsNoManualPrompt() {
        profile.check()
        callbacks.single()(true)
        profile.connect()
        assertEquals(listOf(false), requests)
        assertEquals(ProfileStatus.CONNECTED, profile.status)
    }

    @Test fun offlineOrMissingProfileWaitsForTapAndAllowsRetry() {
        profile.check()
        callbacks.single()(false)
        assertEquals(ProfileStatus.GUEST, profile.status)
        assertEquals(listOf(false), requests)
        profile.connect()
        profile.connect()
        profile.check() // Activity resumed before Google delivered its result.
        assertEquals(listOf(false, true), requests)
        callbacks.last()(false)
        assertEquals(ProfileStatus.RETRY, profile.status)
        profile.connect()
        callbacks.last()(true)
        assertEquals(ProfileStatus.CONNECTED, profile.status)
        assertEquals(listOf(false, true, true), requests)
    }

    @Test fun staleCheckCannotReplaceCurrentAccountState() {
        profile.check()
        profile.check()
        callbacks.last()(false)
        callbacks.first()(true)
        assertEquals(ProfileStatus.GUEST, profile.status)
    }
}
