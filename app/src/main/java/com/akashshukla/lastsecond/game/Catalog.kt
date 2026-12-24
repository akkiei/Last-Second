package com.akashshukla.lastsecond.game

import com.akashshukla.lastsecond.game.Family.*

enum class Family { CLASSIC, TIME, VISIBILITY, DECEPTION, MOTION, TARGET, VISUAL }

enum class Trick(val family: Family, val icon: String, val rule: String, val cue: String) {
    PLAIN(CLASSIC, "0", "Stop as close to zero as you can. Go past it and lose a life.", "Tap just before zero"),
    SPEED_SHIFT(TIME, "×", "The clock changes speed once. Adjust your timing when the rate changes.", "Watch the speed"),
    FREEZE(TIME, "Ⅱ", "The clock pauses, then continues. Wait for it to move again.", "Watch for a pause"),
    ACCELERATION(TIME, "»", "The countdown gets faster all the way to zero. Be ready to tap sooner.", "It gets faster"),
    SLOW_MOTION(TIME, "«", "The clock slows down as it approaches zero. Hold your nerve.", "It gets slower"),
    PULSE(TIME, "≈", "The timer alternates between fast and slow. Follow the numbers.", "Speed alternates"),
    BLACKOUT(VISIBILITY, "?", "The digits vanish near the end. Count the remaining time in your head.", "Remember the rhythm"),
    BLINK(VISIBILITY, "◐", "The digits blink in and out. Keep counting while they are hidden.", "Count through the gaps"),
    FOG(VISIBILITY, "≋", "Clouds gradually cover the digits. Keep track as the clock fades.", "Read through the fog"),
    MISSING_DIGITS(VISIBILITY, "#", "The decimals vanish. When you see 0.??, you have just under one second.", "Estimate the fractions"),
    LAST_GLIMPSE(VISIBILITY, "◉", "You see the clock only at the start. Memorize the time and count down.", "Remember the first reading"),
    FAKEOUT(DECEPTION, "◎", "Only the solid white timer counts. Ignore the dashed decoys.", "Follow the solid ring"),
    SHELL_GAME(DECEPTION, "⇄", "Timers swap places. Track the white timer as it moves.", "Track the white timer"),
    FALSE_FINISH(DECEPTION, "!", "A fake zero will appear. The small clock in the solid frame is always real.", "Ignore the giant zero"),
    IMPOSTER(DECEPTION, "♛", "Several clocks compete for attention. Only the crowned clock counts.", "Watch the crown"),
    DECOY_TARGET(DECEPTION, "▥", "A pointer approaches several lines. Tap just before it reaches the striped line.", "Only stripes count"),
    BOUNCER(MOTION, "↗", "The digits bounce around. Tap anywhere just before zero.", "Follow the bouncing digits"),
    PENDULUM(MOTION, "↔", "The timer swings like a pendulum. Read the digits, then tap anywhere.", "Follow the swing"),
    SHRINK(MOTION, "↘", "The digits shrink as time runs out. Keep watching the center.", "Stay focused"),
    SPIN(MOTION, "↻", "The digits rotate from time to time. They settle before zero.", "Watch the rotation"),
    SPOTLIGHT(MOTION, "●", "A moving light reveals the timer. Read the digits as the beam passes.", "Follow the light"),
    TARGET_TIME(TARGET, "⊙", "The finish is above zero. Tap just before the countdown reaches the target.", "Stop at the target"),
    REVERSE(TARGET, "↑", "The clock counts UP from zero. Tap just before it reaches 5.00.", "Count up to 5.00"),
    SWEET_SPOT(TARGET, "▰", "Tap inside the highlighted range. Aim for the lower edge without going below it.", "Hit the green zone"),
    MOVING_TARGET(TARGET, "↕", "The target changes early on. Wait for LOCKED, then stop just before that number.", "Wait for the lock"),
    MEMORY_TARGET(TARGET, "◇", "Remember the number shown before the round. Stop just before the countdown reaches it.", "Recall your target"),
    HOURGLASS(VISUAL, "⋈", "Watch the sand in the top bulb. Stop just before it empties.", "Before the last grain"),
    FUSE(VISUAL, "✦", "Follow the spark along the fuse. Stop just before it reaches the end.", "Before the spark hits"),
    FALLING_CLOCK(VISUAL, "↓", "The clock drops toward the floor. Stop just before it touches the stripes.", "Before impact"),
    RADAR(VISUAL, "◴", "The needle makes one clockwise sweep. Stop as it returns to the top marker.", "Before the red line"),
    CLOSING_WALLS(VISUAL, "▶◀", "The walls are closing. Stop when the gap is tiny, before they touch.", "Before the walls touch");

    val title = name.replace('_', ' ')
    companion object { val challenges = entries.filter { it != PLAIN } }
}

enum class Boss(val main: Trick, val modifier: Trick) {
    BLIND_RUSH(Trick.BLACKOUT, Trick.SPEED_SHIFT),
    FROZEN_DARKNESS(Trick.BLACKOUT, Trick.FREEZE),
    CATCH_ME(Trick.BOUNCER, Trick.ACCELERATION),
    CHAOS(Trick.FAKEOUT, Trick.SPEED_SHIFT),
    MIND_GAME(Trick.MEMORY_TARGET, Trick.FREEZE),
    FINAL_SPARK(Trick.FUSE, Trick.ACCELERATION),
    MOVING_MYSTERY(Trick.SHELL_GAME, Trick.MISSING_DIGITS),
    GRAVITY(Trick.FALLING_CLOCK, Trick.SLOW_MOTION),
    TUNNEL_VISION(Trick.SHRINK, Trick.BLINK),
    DOUBLE_TROUBLE(Trick.REVERSE, Trick.PULSE);

    val title = name.replace('_', ' ')
}

data class Mastery(val attempts: Int = 0, val stars: Int = 0, val bestUs: Long? = null,
                   val hardSeen: Boolean = false) {
    fun after(r: Round, result: Result): Mastery {
        val earned = when (result.rating) {
            Rating.PERFECT -> 3
            Rating.AMAZING -> 2
            Rating.GOOD -> 1
            else -> 0
        }
        val stop = result.remainingUs?.takeIf { it >= 0 }
        return Mastery(attempts + 1, maxOf(stars, earned),
            listOfNotNull(bestUs, stop).minOrNull(), hardSeen || r.hard)
    }
}

data class CollectionState(
    val records: Map<Trick, Mastery> = emptyMap(),
    val recent: List<Trick> = emptyList(),
    val opener: Trick? = null,
    val lastDay: Long = 0,
    val bag: List<Trick> = emptyList(),
    val lastBoss: Boss? = null
) {
    val stars get() = records.values.sumOf { it.stars }
    val discovered get() = records.keys.count { it != Trick.PLAIN }
}
