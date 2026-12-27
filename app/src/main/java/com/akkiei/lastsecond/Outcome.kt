package com.akkiei.lastsecond

import android.animation.ValueAnimator
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akkiei.lastsecond.game.*
import com.akkiei.lastsecond.game.Result

internal enum class OutcomeStyle(val title: String, val background: Color, val handY: Float, val tilt: Float) {
    EARLY("TOO EARLY", Color(0xffffab6b), 51f, -13f),
    SAFE("SAFE!", Color(0xff91daff), 25f, 4f),
    GOOD("GOOD!", Color(0xff41e0bd), -24f, -7f),
    AMAZING("AMAZING!", Color(0xffa88aff), -49f, 9f),
    PERFECT("PERFECT!", Color(0xffffce25), -60f, -5f),
    EXACT("ON ZERO!", Color(0xff202044), -55f, 4f),
    CLOSE("SO CLOSE!", Color(0xffff91b8), -4f, -12f),
    LATE("TOO LATE", Color(0xffff5749), 23f, 14f),
    TIMEOUT("TIME’S UP!", Color(0xff4659d3), 55f, -5f);

    val foreground get() = if (this == EXACT || this == TIMEOUT) Color.White else ink
    val burst get() = this == PERFECT || this == EXACT
}

internal fun Result.outcomeStyle(): OutcomeStyle = when (rating) {
    Rating.EARLY -> OutcomeStyle.EARLY
    Rating.SAFE -> OutcomeStyle.SAFE
    Rating.GOOD -> OutcomeStyle.GOOD
    Rating.AMAZING -> OutcomeStyle.AMAZING
    Rating.PERFECT -> if (remainingUs == 0L) OutcomeStyle.EXACT else OutcomeStyle.PERFECT
    Rating.LATE -> when {
        remainingUs == null -> OutcomeStyle.TIMEOUT
        remainingUs >= -20_000L -> OutcomeStyle.CLOSE
        else -> OutcomeStyle.LATE
    }
}

internal fun OutcomeStyle.resultTitle(target: Boolean) =
    if (this == OutcomeStyle.EXACT && target) "ON TARGET!" else title

@Composable
internal fun Outcome(p: Play, settings: Settings, next: () -> Unit, leave: () -> Unit, duel: Duel? = null, arcade: Arcade? = null) {
    val result = checkNotNull(p.result)
    val style = result.outcomeStyle()
    val foreground = style.foreground
    val inverse = if (foreground == ink) Color.White else ink
    val exact = style == OutcomeStyle.EXACT
    val lost = result.rating == Rating.LATE
    val target = p.round.targetMs > 0
    val us = result.remainingUs
    val title = style.resultTitle(target)
    val time = when {
        us == null -> "NO TAP"
        target && !lost -> p.round.face(us)
        else -> formatTime(us)
    }
    val nextArcade = arcade?.after(result)
    val badge = when {
        arcade != null -> when {
            arcade.bomb && result.points == 0 -> "PLAYER ${arcade.current+1} OUT"
            arcade.bomb -> "DEFUSED  •  +${result.points} PTS"
            else -> "${nextArcade!!.lives} ♥   •   ${nextArcade.player.points} PTS"
        }
        duel != null -> "+${result.points} THIS ROUND   •   ${duel.score(duel.taps) + result.points} TOTAL"
        p.round.practice -> "PRACTICE"
        result.rating == Rating.EARLY -> "WAIT A LITTLE LONGER"
        lost -> if (p.run.lives == 1) "1 LIFE LEFT" else "${p.run.lives} LIVES LEFT"
        result.rating == Rating.PERFECT && p.run.combo > 1 -> "+${result.points} PTS   •   COMBO ×${p.run.combo}"
        else -> "+${result.points} PTS"
    }
    val animate = !settings.reduced && ValueAnimator.areAnimatorsEnabled()
    val progress = remember(result, animate) { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(progress) {
        if (animate) progress.animateTo(1f, tween(if (exact) 1050 else 740, easing = LinearEasing))
    }
    if (style.burst) Canvas(Modifier.fillMaxSize()) {
        val origin = Offset(center.x, size.height * .65f)
        val radius = size.maxDimension
        repeat(18) {
            drawArc(Color.White.copy(alpha = if (exact) .09f else .23f),
                it * 20f + 12f * progress.value, 8f, true,
                origin - Offset(radius, radius), Size(radius * 2, radius * 2))
        }
    }
    val scale = LocalScale.current
    CompositionLocalProvider(LocalContentColor provides foreground) {
        Poster {
            Box(Modifier.rotate(-4f)) {
                Label(title, 61, Modifier.offset(y = 5.dp).clearAndSetSemantics {}, true,
                    if (foreground == ink) Color.White.copy(alpha = .27f) else ink)
                Label(title, 61, Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite }, true)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Label(time, if (lost) 60 else 108, headline = true, color = if (exact) yellow else foreground)
                if (target) {
                    val detail = if (us != null && us > 0) "   •   ${precision(us)} TO GO" else ""
                    Label("TARGET  ${p.round.target}$detail", 18)
                } else if (style == OutcomeStyle.PERFECT) Label(precision(us), 19)
            }
            p.bestGhost?.let { best ->
                if (us != null && us >= 0L && (result.rating != Rating.EARLY || us < best)) {
                    val difference = kotlin.math.abs(us - best)
                    Label(when {
                        result.rating == Rating.EARLY -> "${precision(difference)} CLOSER ON ${p.round.title}"
                        us == best -> "MATCHED YOUR BEST"
                        us < best -> "NEW BEST  •  ${precision(difference)} CLOSER"
                        else -> "${precision(difference)} FROM YOUR BEST"
                    }, 16)
                }
            }
            if (arcade != null) Label(arcade.heading, 19)
            if (duel != null) {
                val n = duel.taps.size + 1
                val ghost = if (duel.rival.isEmpty()) "" else "   •   GHOST  ${duel.score(duel.rival.take(n))} TOTAL"
                Label("DUEL  $n/5$ghost", 19)
            }
            Label(badge, if (duel == null) 22 else 18, Modifier.background(foreground, CircleShape)
                .padding(horizontal = 22.dp, vertical = 8.dp), color = inverse)
            if (p.round.practice && duel == null && arcade == null) TimingButton(p.timing)
            if (p.needsNextButton) SlowReplayAction(p)
            OutcomeClock(style, Modifier.size((326 * scale).dp, (215 * scale).dp)) { progress.value }
            if (p.round.practice || p.needsNextButton) {
                Button(next, Modifier.fillMaxWidth(.78f).heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = foreground, contentColor = inverse)) {
                    Label(when {
                        nextArcade?.done == true || duel?.taps?.size == 4 -> "SEE RESULTS"
                        arcade?.bomb == true -> "PASS PHONE"
                        p.round.practice && duel == null && arcade == null -> "TRY AGAIN"
                        else -> "NEXT ROUND"
                    }, 31, headline = true)
                }
            }
            if (p.round.practice) TextButton(leave) { Label(if (arcade != null) "EXIT MODE" else if (duel != null) "LEAVE DUEL" else "COLLECTION", 19, color = foreground) }
        }
    }
}

@Composable
internal fun SlowReplayAction(p: Play) {
    val us = p.result?.remainingUs ?: return
    if (p.stoppedAt == null || us !in -100_000L..100_000L) return
    var replay by remember(p.result) { mutableStateOf(false) }
    if (replay) SlowReplay(p) { replay = false }
    ReplayButton { replay = true }
}

@Composable
private fun ReplayButton(open: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val depth = 3.dp
    Button(
        onClick = open,
        interactionSource = interaction,
        modifier = Modifier.padding(bottom = depth).offset { IntOffset(0, if (pressed) depth.roundToPx() else 0) }
            .heightIn(min = 48.dp).drawBehind {
                if (!pressed) drawRoundRect(ink, Offset(0f, depth.toPx()), size, CornerRadius(size.height / 2))
            }.semantics { contentDescription = "Slow replay at quarter speed" },
        shape = CircleShape,
        border = BorderStroke(2.dp, ink),
        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ink),
        contentPadding = PaddingValues(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp)
    ) {
        ButtonGlyph(R.drawable.ic_replay, 25)
        Label("SLOW REPLAY", 20, Modifier.clearAndSetSemantics {}, headline = true)
        Spacer(Modifier.width(10.dp))
        Label("¼×", 20, Modifier.background(ink, CircleShape).padding(horizontal = 10.dp, vertical = 4.dp)
            .clearAndSetSemantics {}, color = yellow)
    }
}

@Composable
private fun SlowReplay(p: Play, close: () -> Unit) {
    val end = checkNotNull(p.stoppedAt)
    val round = p.round
    val start = (end - 500).coerceAtLeast(0)
    val time = remember { Animatable(start.toFloat()) }
    var replay by remember { mutableIntStateOf(0) }
    LaunchedEffect(replay) {
        time.snapTo(start.toFloat())
        time.animateTo(end.toFloat(), tween(((end-start)*4).toInt(), easing = LinearEasing))
    }
    AlertDialog(onDismissRequest = close, containerColor = round.backdrop,
        title = {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("YOUR TAP  •  ¼×", fontFamily = anton, color = round.foreground)
            }
        },
        text = {
            val ms = time.value.toLong()
            val us = round.curve.remainingUs(ms)
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (round.trick == Trick.PLAIN) Label(round.face(us), 66, headline = true, color = ink)
                else ChallengeArt(round, Modifier.fillMaxWidth().height(210.dp), true, { us }, { ms })
                Label(if (ms == end) "TAP" else "${end-ms} ms to tap", 19, color = round.foreground)
            }
        },
        confirmButton = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val action = Modifier.weight(1f).heightIn(min = 48.dp)
                val padding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
                val border = BorderStroke(2.dp, round.foreground)
                Button(onClick = { replay++ }, modifier = action, border = border,
                    colors = ButtonDefaults.buttonColors(containerColor = ink, contentColor = Color.White),
                    contentPadding = padding) {
                    ButtonGlyph(R.drawable.ic_replay, 20)
                    Text("Replay", fontFamily = barlow, fontSize = 18.sp)
                }
                OutlinedButton(onClick = close, modifier = action, border = border,
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = ink),
                    contentPadding = padding) {
                    ButtonGlyph(R.drawable.ic_done, 20)
                    Text("Done", fontFamily = barlow, fontSize = 18.sp)
                }
            }
        })
}
