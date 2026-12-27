package com.akkiei.lastsecond

import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileSessionTest {
    private val requests = mutableListOf<Boolean>()
    private val callbacks = mutableListOf<(Boolean) -> Unit>()
    private val names = mutableListOf<(String?) -> Unit>()
    private val profile = ProfileSession(loadName = { names += it }) { interactive, finish ->
        requests += interactive
        callbacks += finish
    }

    @Test fun accountChangeClearsNameAndRejectsLateReplies() {
        profile.check()
        callbacks.last()(true)
        profile.check()
        callbacks.last()(true)
        names.last()("  Nova  ")
        names.first()("Old player")
        assertEquals("Nova", profile.displayName)
        profile.check()
        assertEquals(null, profile.displayName)
        callbacks.last()(false)
        assertEquals(2, names.size)
        assertEquals(ProfileStatus.GUEST, profile.status)
    }

    @Test fun missingNameDoesNotUndoAuthentication() {
        for (name in listOf(null, "   ")) {
            profile.check()
            callbacks.last()(true)
            names.last()(name)
            assertEquals(ProfileStatus.CONNECTED, profile.status)
            assertEquals(null, profile.displayName)
        }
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
