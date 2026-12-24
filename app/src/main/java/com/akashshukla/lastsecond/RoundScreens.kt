package com.akashshukla.lastsecond

import android.animation.ValueAnimator
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.akashshukla.lastsecond.game.*
import kotlin.math.sin

private val Trick.title get() = name.replace('_', ' ')
private fun hint(r: Round) = when (r.trick) {
    Trick.BLACKOUT -> "Count in your head when the digits vanish"
    Trick.SPEED_SHIFT -> "Watch for a change in speed"
    Trick.FAKEOUT -> "Follow the solid ring"
    Trick.PLAIN -> when (r.number) {
        1 -> "Tap as close to zero as you can"
        2 -> "Go past zero and lose a life"
        3 -> "Chain Perfects for bonus points"
        else -> "Take a breather"
    }
}

@Composable
fun Countdown(p: Play, model: PlayModel, settings: Settings) {
    val r = p.round
    val k = LocalScale.current
    if (p.phase == Phase.READY) {
        Poster {
            Label("ROUND  ${r.number}", 34)
            Label(if (r.trick == Trick.PLAIN) "READY?" else r.trick.title, 56, headline = true)
            if (r.number <= 6) Label(hint(r), 18)
        }
        return
    }
    val timer = model.time
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height((24 * k).dp))
            Row(Modifier.fillMaxWidth(.9f), horizontalArrangement = Arrangement.SpaceBetween) {
                Label("♥".repeat(p.run.lives) + "♡".repeat(3 - p.run.lives), 24,
                    color = if (r.trick == Trick.PLAIN) red else LocalContentColor.current)
                Label("ROUND ${r.number}", 21)
                Label("${p.run.score} PTS", 21)
            }
            Spacer(Modifier.height((36 * k).dp))
            Label(if (r.trick == Trick.PLAIN) "STOP BEFORE ZERO" else r.trick.title, 23)
            Spacer(Modifier.height((18 * k).dp))
            if (r.trick == Trick.FAKEOUT) {
                Timers(r, timer)
            } else {
                val shifted by remember(r) { derivedStateOf { r.shifted(timer.longValue) } }
                Box(Modifier.rotate(if (shifted && !settings.reduced) -5f else 0f)) {
                    Digits(139) { r.face(timer.longValue) }
                }
                if (shifted) Label("×${r.curve.finalSpeed.usPerMs / 1000.0} SPEED", 23)
            }
            val late by remember(r) { derivedStateOf { r.trick != Trick.BLACKOUT && timer.longValue < 0 } }
            Label(if (late) "PAST ZERO" else "TAP TO STOP", 22)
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
        } else if (r.trick == Trick.BLACKOUT) {
            Canvas(Modifier.align(Alignment.BottomCenter).padding(bottom = (105*k).dp).size((146*k).dp)) {
                for (x in listOf(.28f, .72f)) {
                    drawCircle(Color.White, size.width * .2f, Offset(size.width*x, center.y))
                    drawCircle(ink, size.width * .09f, Offset(size.width*x, center.y - size.height * .05f))
                }
            }
        } else if (r.trick == Trick.SPEED_SHIFT) {
            Canvas(Modifier.fillMaxWidth().height((200*k).dp).align(Alignment.BottomCenter)) {
                for (i in 0..3) {
                    val y = size.height * (.12f + i * .19f)
                    val x = size.width * (if (i % 2 == 0) .25f else .15f)
                    drawLine(Color.White.copy(alpha = .48f), Offset(0f, y), Offset(x, y - 12f), 4.dp.toPx(), StrokeCap.Round)
                }
            }
            Clock(false, Modifier.align(Alignment.BottomCenter).padding(bottom = (55*k).dp).size((170*k).dp))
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
private fun Timers(r: Round, timer: LongState) {
    val k = LocalScale.current
    for (slot in 0..r.decoys) {
        val real = slot == r.realSlot
        Box(Modifier.padding(vertical = (5*k).dp).size((224*k).dp, (84*k).dp)
            .drawBehind {
                if (real) drawRoundRect(Color.White, cornerRadius = CornerRadius(size.height/2))
                val stroke = if (real) Stroke(5.dp.toPx())
                    else Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f)))
                drawRoundRect(ink, cornerRadius = CornerRadius(size.height/2), style = stroke)
            }, contentAlignment = Alignment.Center) {
            Digits(52) { r.face(timer.longValue, slot) }
        }
    }
}

@Composable
fun Outcome(p: Play, settings: Settings, next: () -> Unit) {
    val result = checkNotNull(p.result)
    val us = result.remainingUs
    val won = result.rating == Rating.PERFECT
    val lost = result.rating == Rating.LATE
    val title = when {
        us == null -> "TIME’S UP!"
        us == 0L -> "ON ZERO!"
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
            }) { Label(formatTime(us), if (lost) 45 else 112, headline = true) }
        }
        if (won) Label(precision(us), 21)
        Label(if (lost) "LIVES LEFT   ${p.run.lives}" else "+${result.points} PTS", 31)
        if (won) Label("COMBO ×${p.run.combo}", 24, modifier = Modifier.background(ink, CircleShape)
            .padding(horizontal = 20.dp, vertical = 6.dp), color = Color.White)
        Clock(won, Modifier.size((175 * LocalScale.current).dp), lost = lost)
        if (lost && p.run.lives > 0) Action("NEXT ROUND", next)
    }
}

@Composable
fun Rays(combo: Int) {
    Canvas(Modifier.fillMaxSize()) {
        val count = 10 + combo * 2
        val radius = size.maxDimension
        val bounds = Size(radius * 2, radius * 2)
        repeat(count) {
            drawArc(Color.White.copy(alpha = .13f), it * 360f / count, 150f / count,
                true, center - Offset(radius, radius), bounds)
        }
    }
}
