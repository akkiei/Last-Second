package com.akashshukla.lastsecond

import android.animation.ValueAnimator
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
import com.akashshukla.lastsecond.game.*
import kotlin.math.sin

@Composable
fun Countdown(p: Play, model: PlayModel, settings: Settings) {
    val r = p.round
    val k = LocalScale.current
    if (p.phase == Phase.INTRO) {
        Lesson(r, settings.reduced, model::acknowledge)
        return
    }
    if (p.phase == Phase.READY) {
        Poster {
            Label(if (r.practice) "PRACTICE" else if(p.dailyDay != null) "DAILY   ${r.number}/10" else "ROUND  ${r.number}", 29)
            Label(if (r.trick == Trick.PLAIN) "READY?" else r.title, minOf(54,540/r.title.length), headline = true)
            Label(when (r.trick) {
                Trick.PLAIN -> if (r.number == 2) "Go past zero and lose a life" else "Tap just before zero"
                Trick.MEMORY_TARGET -> "REMEMBER  ${r.target}"
                else -> r.cue()
            }, 20)
        }
        return
    }
    val timer = model.time
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height((24 * k).dp))
            Row(Modifier.fillMaxWidth(.9f), horizontalArrangement = Arrangement.SpaceBetween) {
                if (r.practice) {
                    Label("PRACTICE", 21)
                    Label("NO RECORDS", 21)
                } else {
                    Label("♥".repeat(p.run.lives) + "♡".repeat(3 - p.run.lives), 24,
                        color = if (r.trick == Trick.PLAIN) red else LocalContentColor.current)
                    Label(if (p.dailyDay != null) "DAILY ${r.number}/10" else "ROUND ${r.number}", 21)
                    Label("${p.run.score} PTS", 21)
                }
            }
            Spacer(Modifier.height((36 * k).dp))
            Label(if (r.trick == Trick.PLAIN) "STOP BEFORE ZERO" else r.title, 26, headline = true)
            Spacer(Modifier.height((16 * k).dp))
            if (r.trick == Trick.PLAIN) {
                Digits(139) { r.face(timer.longValue) }
            } else {
                Label(r.cue(), 21)
                val still = settings.reduced || !ValueAnimator.areAnimatorsEnabled()
                ChallengeArt(r,Modifier.size((360*k).dp,(395*k).dp),still,
                    { timer.longValue }, { model.elapsedMs.longValue })
                r.boss?.let {
                    val changed by remember(r) { derivedStateOf { r.shifted(timer.longValue) } }
                    val cue = if (changed) "Speed ×${r.curve.finalSpeed.usPerMs / 1000.0}" else it.modifier.cue
                    Label("2× POINTS   •   $cue", 17)
                }
            }
            val late by remember(r) { derivedStateOf { !r.hidden(timer.longValue) && timer.longValue < 0 } }
            Label(if (late) "TOO LATE" else "TAP ANYWHERE", 20)
        }
        if (r.trick == Trick.PLAIN) {
            val nervous by remember { derivedStateOf { timer.longValue <= 2_000_000 } }
            val still = settings.reduced || !ValueAnimator.areAnimatorsEnabled()
            Column(Modifier.align(Alignment.BottomCenter), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().height((340 * k).dp).clipToBounds()) {
                    // Move one cached layer without measuring the screen on every frame.
                    Column(Modifier.graphicsLayer {
                        val fraction = (timer.longValue / (r.curve.startMs * 1000f)).coerceIn(0f, 1f)
                        translationY = ((if (still) 128f else 162 * (1 - fraction)) * k).dp.toPx()
                    }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Clock(false, Modifier.size((160 * k).dp), nervous = nervous)
                        Spacer(Modifier.fillMaxWidth().height((180 * k).dp).background(Color(0xffff9a1a)))
                    }
                }
                Canvas(Modifier.fillMaxWidth().height(10.dp).background(ink)) {
                    var x = 0f
                    while (x < size.width) {
                        drawLine(Color.White, Offset(x, size.height), Offset(x + size.height, 0f), size.height * .65f)
                        x += size.height * 2
                    }
                }
            }
        }
    }
}

@Composable
private fun Digits(height: Int, value: () -> String) {
    val resources = androidx.compose.ui.platform.LocalResources.current
    val color = LocalContentColor.current
    val font = (height * LocalScale.current).dp
    val paint = remember(color, resources) {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            typeface = resources.getFont(R.font.anton)
            textAlign = android.graphics.Paint.Align.CENTER
            this.color = color.toArgb()
        }
    }
    val centers = remember { floatArrayOf(.295f, .725f, 1.155f, 1.745f) }
    Canvas(Modifier.size(font * 2.04f, font * 1.42f)) {
        val text = value()
        paint.textSize = font.toPx()
        val baseline = center.y - (paint.ascent() + paint.descent()) / 2
        if (text == "LATE") {
            val canvas = drawContext.canvas.nativeCanvas
            paint.textSize *= .82f
            canvas.drawText(text, center.x, center.y - (paint.ascent() + paint.descent()) / 2, paint)
            return@Canvas
        }
        for (i in centers.indices) {
            drawContext.canvas.nativeCanvas.drawText(text, i, i + 1, centers[i] * paint.textSize, baseline, paint)
        }
    }
}

@Composable
fun Outcome(p: Play, settings: Settings, next: () -> Unit, leave: () -> Unit) {
    val result = checkNotNull(p.result)
    val us = result.remainingUs
    val won = result.rating == Rating.PERFECT
    val lost = result.rating == Rating.LATE
    val title = when {
        us == null -> "TIME’S UP!"
        us == 0L -> if (p.round.targetMs > 0) "ON TARGET!" else "ON ZERO!"
        lost && us >= -20000 -> "SO CLOSE!"
        lost -> "TOO LATE"
        result.rating == Rating.EARLY -> "TOO EARLY"
        else -> result.rating.name + "!"
    }
    val progress = remember(p.round) { Animatable(0f) }
    LaunchedEffect(p.round) {
        if (!settings.reduced && ValueAnimator.areAnimatorsEnabled()) progress.animateTo(1f, tween(if (lost) 300 else 200))
    }
    Poster {
        Label(title, 58, Modifier.rotate(-4f), true)
        if (us != null) {
            Box(Modifier.graphicsLayer {
                val t = progress.value
                if (lost) translationX = 10.dp.toPx() * sin(25f * t) * (1 - t)
                else {
                    scaleX = 1 + .15f * sin(Math.PI.toFloat() * t)
                    scaleY = scaleX
                }
            }) {
                val value = if (p.round.targetMs > 0 && !lost) p.round.face(us) else formatTime(us)
                Label(value, if (lost) 45 else 112, headline = true)
            }
        }
        if (won && p.round.targetMs == 0L) Label(precision(us), 21)
        if (p.round.targetMs > 0) {
            val detail = if (us != null && us >= 0) "   •   ${precision(us)} TO GO" else ""
            Label("TARGET  ${p.round.target}$detail", 17)
        }
        Label(if (p.round.practice) "PRACTICE" else if (lost) "LIVES LEFT   ${p.run.lives}" else "+${result.points} PTS", 31)
        if (won && !p.round.practice) Label("COMBO ×${p.run.combo}", 24, modifier = Modifier.background(ink, CircleShape)
            .padding(horizontal = 20.dp, vertical = 6.dp), color = Color.White)
        Clock(won, Modifier.size((175 * LocalScale.current).dp), lost = lost)
        if (p.round.practice) {
            Action("TRY AGAIN", next)
            TextButton(leave) { Label("COLLECTION",19,color=ink) }
        } else if (lost && p.run.lives > 0 && !p.lastDaily) Action("NEXT ROUND", next)
    }
}

@Composable
fun Rays(combo: Int, reduced: Boolean) {
    val burst = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (!reduced && ValueAnimator.areAnimatorsEnabled()) burst.animateTo(1f, tween(720))
    }
    Canvas(Modifier.fillMaxSize()) {
        val count = 10 + combo * 2
        val radius = size.maxDimension
        val bounds = Size(radius * 2, radius * 2)
        repeat(count) {
            val angle = it * 360f / count + burst.value * 14
            if (burst.value > 0f) {
                val rad = Math.toRadians(angle.toDouble())
                val distance = size.width * (.12f + burst.value * .55f)
                drawCircle(if (it%2 == 0) ink else yellow, (1-burst.value)*10.dp.toPx(),
                    center + Offset(kotlin.math.cos(rad).toFloat(),sin(rad).toFloat())*distance)
            }
            drawArc(Color.White.copy(alpha = .13f), angle, 150f / count,
                true, center - Offset(radius, radius), bounds)
        }
    }
}
