package com.akkiei.lastsecond.game

import com.akkiei.lastsecond.game.Trick.*
import kotlin.random.Random

data class Round(
    val number: Int, val trick: Trick, val curve: TimeCurve, val realSlot: Int = 0,
    val hard: Boolean = number >= 13, val targetMs: Long = 0, val boss: Boss? = null,
    val introduction: Boolean = false, val readyMs: Long = 800, val practice: Boolean = false,
    val ghost: JumpScare? = null, val mystery: Boolean = false, val assisted: Boolean = false
) {
    val hideAtMs get() = if (hard) 2800 else 2000
    val decoys get() = if (hard) 4 else 2
    val multi get() = trick == FAKEOUT || trick == SHELL_GAME || trick == IMPOSTER
    val zoneMs get() = if (hard) 310 else 550
    val key get() = boss?.let { "BOSS_${it.name}" } ?: trick.name
    val title get() = boss?.title ?: trick.title
    fun has(t: Trick) = trick == t || boss?.modifier == t
    val target get() = formatTime(targetMs * 1000)
    val window get() = "$target – ${formatTime((targetMs + zoneMs) * 1000)}"
    fun classify(us: Long): Rating = if (trick == SWEET_SPOT && us > zoneMs * 1000L) Rating.EARLY else judge(us)
}

// Fraction of the initial gap closed. The engine clock is the only source of motion.
fun Trick.contactProgress(progress: Float): Float {
    val p = progress.coerceIn(0f, 1f)
    return when (this) {
        EGG_DROP, GUILLOTINE -> p * p
        MAGNETIC_PULL -> p * (.25f + .75f * p * p)
        SHARK_ATTACK, ALIEN_ABDUCTION, EMERGENCY_BRAKE -> p * (.6f + .4f * p)
        FIST_BUMP, BOMB_SQUAD, RISING_WATER, LAST_FLAME, BLACK_HOLE -> p
        BUBBLE_POP, BALLOON_BURST -> p * (1.5f - .5f * p)
        else -> error("No contact motion for $this")
    }
}

fun buildRound(t: Trick, n: Int, hard: Boolean, random: Random,
               boss: Boss? = null, previousSlot: Int = -1): Round {
    val effect = boss?.modifier ?: t
    val start = when {
        t.family == Family.CONTACT -> if (hard) random.nextLong(150, 221)*10 else random.nextLong(230, 341)*10
        t == REVERSE || n <= 5 || boss != null -> 5000L
        else -> random.nextLong(300, 501) * 10
    }
    val ramp = if (hard) 65 else 45
    val curve = when (effect) {
        SPEED_SHIFT -> {
            val faster = random.nextBoolean()
            val rate = when {
                hard && faster -> Speed.HARD_FAST
                hard -> Speed.HARD_SLOW
                faster -> Speed.FAST
                else -> Speed.SLOW
            }
            val shift = if (t == BLACKOUT) 1200 else random.nextLong(1000, start - 1499)
            TimeCurve(start, listOf(Stretch(shift, Speed.NORMAL)), rate)
        }
        FREEZE -> {
            val pause = if (t == BLACKOUT) 1200 else random.nextLong(800, start - 1200)
            TimeCurve(start, listOf(Stretch(pause, Speed.NORMAL), Stretch(if (hard) 800 else 550, Speed.FROZEN)))
        }
        PULSE -> {
            val length = if (hard) 420L else 650L
            val fast = if (hard) Speed.HARD_FAST else Speed.FAST
            val slow = if (hard) Speed.HARD_SLOW else Speed.SLOW
            val parts = mutableListOf<Stretch>()
            var left = start * 1000
            var rate = slow
            while (left > length * rate.usPerMs + 300_000) {
                parts += Stretch(length, rate)
                left -= length * rate.usPerMs
                rate = if (rate == slow) fast else slow
            }
            TimeCurve(start, parts, rate)
        }
        ACCELERATION -> TimeCurve(start, rampPercent = ramp)
        SLOW_MOTION -> TimeCurve(start, rampPercent = -ramp)
        else -> TimeCurve(start)
    }
    val target = when {
        t == REVERSE -> 5000L
        t.family != Family.TARGET -> 0L
        hard -> random.nextLong(50, 251) * 10
        else -> random.nextLong(1, 6) * 500
    }
    val r = Round(n, t, curve, hard = hard, targetMs = target, boss = boss)
    return if (r.multi) r.copy(realSlot = (0..r.decoys).filter { it != previousSlot }.random(random)) else r
}

class RoundPicker(
    private val random: Random = Random.Default,
    initial: CollectionState = CollectionState(),
    private val today: Long = 0,
    private val adaptive: Boolean = true
) {
    private val tutorial = initial.discovered == 0
    private val known = initial.records.keys.toMutableSet()
    private val history = initial.recent.toMutableList()
    private val bag = initial.bag.toMutableList()
    private val original = initial
    private val skills = initial.records.toMutableMap()

    fun learned(t: Trick, mastery: Mastery) {
        skills[t] = mastery
    }
    private var opener = initial.opener
    private var lastBoss = initial.lastBoss
    private var fresh = 0
    private var lastSlot = -1

    fun progress(records: Map<Trick, Mastery>) =
        CollectionState(records, history.toList(), opener, today, bag.toList(), lastBoss)

    private fun choose(n: Int): Trick {
        val unseen = Trick.challenges.filterNot { it in known }
        // Ensure at least one known pair for the first boss, even after a short tutorial run.
        if (n == 4 && Boss.entries.none { it.main in known && it.modifier in known }) {
            val partner = Boss.entries.firstOrNull { it.main in known && it.modifier in unseen }
            if (partner != null) return partner.modifier
        }
        val teach = unseen.isNotEmpty() && ((fresh < 3 && n in listOf(2, 4, 6)) ||
            (known.size < 4 && fresh < 3) || n % 9 == 0)
        val pool = if (teach) unseen else Trick.challenges.filter { it in known }
        if (pool.isEmpty()) return unseen.random(random)
        val eligible = pool.filter { it != history.lastOrNull() && (n != 2 || it != opener) }
            .ifEmpty { if (unseen.isNotEmpty()) unseen else pool }
        val rested = eligible.filterNot { it in history }.ifEmpty { eligible }
        val varied = rested.filter { it.family != history.lastOrNull()?.family }.ifEmpty { rested }
        if (bag.none { it in varied }) bag.addAll(varied.shuffled(random))
        return bag.first { it in varied }
    }

    fun next(previous: Round? = null): Round {
        val n = (previous?.number ?: 0) + 1
        val boss = if (n % 10 == 0) {
            val available = Boss.entries.filter { it.main in known && it.modifier in known }
            available.filter { it != lastBoss && it.main != previous?.trick }.ifEmpty { available }
                .randomOrNull(random)
        } else null
        val t = when {
            boss != null -> boss.main
            n == 1 || n % 7 == 0 -> PLAIN
            tutorial && n <= 6 -> listOf(PLAIN, BLACKOUT, SPEED_SHIFT, EGG_DROP, FAKEOUT)[n - 2]
            else -> choose(n)
        }
        val record = original.records[t] ?: Mastery()
        val skill = skills[t] ?: record
        val assist = adaptive && boss == null && skill.needsHelp
        val new = t != PLAIN && t !in known
        val hard = n >= 13 && !new && t != PLAIN && (boss != null || !adaptive || skill.readyForHard)
        val reminder = today - original.lastDay >= 7 && n <= 2
        val intro = boss != null || new || (hard && !record.hardSeen && t !in hardIntroduced)
        if (hard) hardIntroduced += t
        if (boss != null) lastBoss = boss
        if (new) fresh++
        if (t != PLAIN) {
            if (n == 2 || tutorial && n == 3) opener = t
            history.add(t)
            if (history.size > 8) history.removeAt(0)
            bag.remove(t)
            known.add(t)
        }
        val r = buildRound(t, n, hard, random, boss, lastSlot)
        if (r.multi) lastSlot = r.realSlot
        val count = record.attempts + (seen[t] ?: 0)
        seen[t] = (seen[t] ?: 0) + 1
        val ready = if (assist) 2200L else if (t != PLAIN && !intro && (count < 3 || reminder)) 1500L else 800L
        val mystery = !assist && !intro && boss == null && t.family == Family.CONTACT &&
            record.attempts >= 2 && n > 5 && random.nextInt(5) == 0
        return r.copy(introduction = intro, readyMs = ready, mystery = mystery, assisted = assist)
    }

    private val seen = mutableMapOf<Trick, Int>()
    private val hardIntroduced = mutableSetOf<Trick>()
}

fun Round.hidden(us: Long): Boolean = when {
    trick == BLACKOUT -> us <= hideAtMs * 1000L
    trick == LAST_GLIMPSE -> us <= (curve.startMs - if (hard) 700 else 1100) * 1000
    has(BLINK) -> us > 350_000 && (curve.startMs * 1000 - us) % 1_100_000 > if (hard) 420_000 else 660_000
    else -> false
}

fun Round.shifted(us: Long) = has(SPEED_SHIFT) &&
    us <= (curve.startMs - curve.stretches.first().durationMs) * 1000L

private val decoyRates = intArrayOf(123, 81, 145, 92, 112)

fun Round.displayUs(slot: Int, realUs: Long): Long {
    if (slot == realSlot) return realUs.coerceAtLeast(0)
    val start = curve.startMs * 1000
    return (start - (start - realUs) * decoyRates[slot] / 100).coerceAtLeast(0)
}

private val faces = Array(801) { formatTime(it * 10_000L) }

fun Round.face(realUs: Long, slot: Int = realSlot): String {
    if (hidden(realUs)) return "?.??"
    if (slot == realSlot && realUs < 0) return "LATE"
    val us = displayUs(slot, realUs)
    if (has(MISSING_DIGITS) && us < hideAtMs * 1000L) return "${us / 1_000_000}.??"
    // Round the distance down before subtracting it from an ascending target.
    val shown = if (trick == REVERSE) targetMs * 1000 - us / 10_000 * 10_000 else targetMs * 1000 + us
    return faces.getOrNull((shown / 10_000).toInt()) ?: formatTime(shown)
}
