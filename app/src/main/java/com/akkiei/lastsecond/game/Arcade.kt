package com.akkiei.lastsecond.game

import kotlin.random.Random

enum class Mode(val title: String, val description: String) {
    BOMB("PASS THE BOMB", "2–6 players • One phone"),
    HAUNTED("HAUNTED CLOCK", "Survive six haunted countdowns"),
    WATCHER("THE WATCHER", "Horror • Count in the dark")
}

data class Seat(val points: Int = 0, val timing: Timing = Timing(), val out: Boolean = false)

data class Arcade(
    val mode: Mode, val players: List<Seat> = listOf(Seat()), val current: Int = 0,
    val turn: Int = 1, val lives: Int = 2
) {
    init { require(if (mode == Mode.BOMB) players.size in 2..6 else players.size == 1) }
    val bomb get() = mode == Mode.BOMB
    val done get() = if (bomb) players.count { !it.out } == 1 else lives == 0 || turn > 6
    val player get() = players[current]
    val heading get() = if (bomb) "PLAYER ${current+1}" else "ROUND $turn / 6"
    val hiddenMs get() = 700L + 400L * turn
    val cue get() = when (mode) {
        Mode.BOMB -> "Tap in the last second before zero"
        Mode.WATCHER -> "Count through the darkness"
        Mode.HAUNTED -> when (turn) {
            2, 5 -> "Watch for a change of speed"
            3, 6 -> "The clock freezes once"
            else -> "Ignore the ghost"
        }
    }
    fun round(random: Random = Random.Default): Round {
        check(!done)
        val trick = when (mode) {
            Mode.BOMB -> Trick.PLAIN
            Mode.WATCHER -> Trick.BLACKOUT
            Mode.HAUNTED -> when (turn) {
                2,5 -> Trick.SPEED_SHIFT
                3,6 -> Trick.FREEZE
                else -> Trick.PLAIN
            }
        }
        val curve = when (mode) {
            Mode.BOMB -> TimeCurve((4500L - 350L * (turn - 1)).coerceAtLeast(1500L))
            Mode.WATCHER -> TimeCurve(random.nextLong(42, 61) * 100)
            Mode.HAUNTED -> buildRound(trick, 1, turn > 3, random).curve
        }
        val ghost = if (mode == Mode.HAUNTED) JumpScare(
            curve.zeroAtMs - random.nextLong(850, 2400), GhostSpot.entries.random(random),
            listOf(ScareVisual.WRAITH, ScareVisual.BATS, ScareVisual.CYCLOPS, ScareVisual.EYES,
                ScareVisual.CLAWS, ScareVisual.SCREAM)[turn-1], ScareSound.entries.random(random)
        ) else null
        return Round(turn, trick, curve, readyMs = 1000, practice = true, ghost = ghost)
    }

    fun after(result: Result): Arcade {
        check(!done)
        val miss = result.points == 0
        val updated = players.toMutableList()
        updated[current] = Seat(player.points + result.points, player.timing.add(result), bomb && miss)
        val next = if (!bomb) 0 else (1..players.size).map { (current + it) % players.size }.first { !updated[it].out }
        return copy(players = updated, current = next, turn = turn + 1,
            lives = if (!bomb && miss) lives - 1 else lives)
    }
}
