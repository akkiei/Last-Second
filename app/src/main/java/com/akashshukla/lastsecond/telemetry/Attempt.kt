package com.akashshukla.lastsecond.telemetry

import com.akashshukla.lastsecond.game.*
import com.akashshukla.lastsecond.game.Result

// No user-entered strings or device IDs. Each run gets an unrelated random token.
data class Attempt(
    val build: String, val player: Int, val runId: String, val day: String,
    val number: Int, val challenge: String, val tier: String,
    val startMs: Long, val zeroMs: Long, val shiftMs: Long?, val speed: Long,
    val hideMs: Int?, val decoys: Int?, val realSlot: Int?,
    val outcome: String, val remainingUs: Long?, val tapMs: Long?, val delayMs: Long?,
    val points: Int, val total: Int, val lives: Int, val combo: Int,
    val restarts: Int, val sound: Boolean, val haptic: Boolean, val reduced: Boolean
) {
    fun values(): List<Any?> = listOf(
        build, player, runId, day, number, challenge, tier, startMs, zeroMs, shiftMs, speed,
        hideMs, decoys, realSlot, outcome, remainingUs, tapMs, delayMs, points, total,
        lives, combo, restarts, sound, haptic, reduced
    )

    companion object {
        val columns = ("build,player,run_id,day,round_no,challenge,tier,start_ms,zero_ms,shift_ms," +
            "speed_us_per_ms,hide_ms,decoys,real_slot,outcome,remaining_us,tap_ms,delivery_ms," +
            "points,total_score,lives_after,combo_after,restarts,sound,haptic,reduced_motion").split(',')

        fun outcome(result: Result?) = when {
            result == null -> "EXIT"
            result.remainingUs == null -> "TIMEOUT"
            else -> result.rating.name
        }
    }
}

data class Observation(val challenge: String, val tier: String, val number: Int, val outcome: String)
data class Breakdown(val label: String, val rows: List<Observation>) {
    private val counts = rows.groupingBy { it.outcome }.eachCount()
    fun count(key: String) = counts[key] ?: 0
    val attempts = rows.size - count("EXIT")
    val losses = count("TIMEOUT") + count("LATE")
    val precise = count("GOOD") + count("AMAZING") + count("PERFECT")
    fun percent(n: Int) = if (attempts == 0) "—" else "${(n * 100 + attempts / 2) / attempts}%"
}

fun breakdown(rows: List<Observation>, byRound: Boolean): List<Breakdown> {
    if (byRound) return rows.groupBy { it.number }.toSortedMap().map { (n, group) ->
        Breakdown("Round $n", group)
    }
    return rows.groupBy { it.challenge.replace('_', ' ') + " · " + it.tier }.map { (name, group) ->
        Breakdown(name, group)
    }.sortedByDescending { if (it.attempts == 0) -1.0 else it.losses.toDouble() / it.attempts }
}
