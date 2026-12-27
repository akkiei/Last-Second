package com.akkiei.lastsecond.game

import kotlin.random.Random

// Coordinates are relative to the free space below the tap instruction.
enum class GhostSpot(val x: Float, val y: Float) {
    HIGH_LEFT(-1f, -1f), HIGH_CENTER(0f, -1f), HIGH_RIGHT(1f, -1f),
    LOW_LEFT(-1f, 1f), LOW_CENTER(0f, 1f), LOW_RIGHT(1f, 1f)
}

enum class ScareVisual { WRAITH, SCREAM, CYCLOPS, BATS, CLAWS, EYES,
    GAME_OVER, FALSE_TAP, CRACKS, HEARTBEAT, COUNTDOWN, HAND, LIGHTS_OUT, CONGRATS
}
enum class ScareSound { SNARL, WAIL, SCRAPE, HISS }

data class JumpScare(
    val atMs: Long, val spot: GhostSpot, val visual: ScareVisual, val sound: ScareSound
) {
    val duration get() = when (visual) {
        ScareVisual.HEARTBEAT, ScareVisual.COUNTDOWN -> 1550L
        ScareVisual.GAME_OVER, ScareVisual.CONGRATS -> 650L
        else -> DURATION
    }
    fun visible(elapsedMs: Long) = elapsedMs - atMs in 0L until duration
    fun starts(previousMs: Long, elapsedMs: Long) =
        previousMs < atMs && elapsedMs - atMs in 0L..80L

    companion object {
        const val DURATION = 420L
    }
}

// Separate random stream so turning distractions off never changes the deck.
class JumpScares(private val random: Random = Random.Default) {
    private var nextAllowed = 6
    private var previous: JumpScare? = null

    fun decorate(round: Round): Round {
        if (round.assisted || round.number < nextAllowed || round.introduction || round.boss != null ||
            round.trick.family !in eligible || round.curve.zeroAtMs < 2000 ||
            random.nextInt(4) != 0) return round
        nextAllowed = round.number + 4
        return schedule(round)
    }

    fun schedule(round: Round): Round {
        val visual = ScareVisual.entries.filterNot {
            it == previous?.visual || (round.curve.zeroAtMs < 2900 &&
                (it == ScareVisual.HEARTBEAT || it == ScareVisual.COUNTDOWN))
        }.random(random)
        val lead = when (visual) {
            ScareVisual.HEARTBEAT, ScareVisual.COUNTDOWN -> random.nextLong(2100, minOf(2700, round.curve.zeroAtMs - 700))
            else -> random.nextLong(1200, minOf(2200, round.curve.zeroAtMs - 700))
        }
        // Choose once per round so animation frames and pause/resume keep the same cue.
        val cue = JumpScare(
            round.curve.zeroAtMs - lead,
            GhostSpot.entries.filterNot { it == previous?.spot }.random(random),
            visual,
            ScareSound.entries.filterNot { it == previous?.sound }.random(random)
        )
        previous = cue
        return round.copy(ghost = cue)
    }

    private val eligible = setOf(Family.CLASSIC, Family.TIME, Family.MOTION, Family.TARGET)
}
