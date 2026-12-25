package com.akashshukla.lastsecond.game

// The SDK can send reward and dismissal in either order. Never resume behind an ad.
class ContinueGate(private val grant: () -> Unit) {
    private var earned = false
    private var closed = false
    private var done = false
    fun reward() { earned = true; settle() }
    fun dismiss() { closed = true; settle() }
    fun fail() { done = true }
    private fun settle() {
        if (!done && earned && closed) {
            done = true
            grant()
        }
    }
}
