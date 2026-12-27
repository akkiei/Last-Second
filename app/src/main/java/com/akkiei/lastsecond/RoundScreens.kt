package com.akkiei.lastsecond

import android.animation.ValueAnimator
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.*
import com.akkiei.lastsecond.game.*

@Composable
fun Countdown(p: Play, model: PlayModel, settings: Settings, match: Duel?, collection: CollectionState) {
    val r = p.round
    val k = LocalScale.current
    if (p.phase == Phase.INTRO) {
        Lesson(r, settings.reduced, model::acknowledge, duel = match != null)
        return
    }
    if (p.phase == Phase.READY) {
        Poster {
            Label(if (match != null) "DUEL  ${r.number}/5" else if (r.practice) "PRACTICE" else if(p.dailyDay != null) "DAILY   ${r.number}/10" else "ROUND  ${r.number}", 29)
            Label(if (r.mystery) "MYSTERY!" else if (r.trick == Trick.PLAIN) "READY?" else r.title, minOf(54,540/r.title.length), headline = true)
            Label(if (r.mystery) "Watch for the object" else when (r.trick) {
                Trick.PLAIN -> if (r.number == 2) "Go past zero and lose a life" else "Tap just before zero"
                Trick.MEMORY_TARGET -> "REMEMBER  ${r.target}"
                else -> r.cue()
            }, 20)
        }
        return
    }
    val timer = model.time
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().zIndex(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height((24 * k).dp))
            Row(Modifier.fillMaxWidth(.9f), horizontalArrangement = Arrangement.SpaceBetween) {
                if (r.practice) {
                    Label(if (match == null) "PRACTICE" else "DUEL  ${r.number}/5", 21)
                    Label(if (match == null) "NO RECORDS" else "${match.score(match.taps)} TOTAL", 21)
                } else {
                    Label("♥".repeat(p.run.lives) + "♡".repeat(3 - p.run.lives), 24,
                        Modifier.clearAndSetSemantics {
                            contentDescription = if (p.run.lives == 1) "1 life left" else "${p.run.lives} lives left"
                        },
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
            val rival = match?.rival?.getOrNull(r.number-1)
            if (r.practice && match == null && r.boss == null && r.ghost == null) {
                val best = collection.records[r.trick]?.bestUs
                if (best != null) {
                    val passed by remember(r,best) { derivedStateOf { timer.longValue <= best } }
                    Label(if (passed) "BEST TAP  •  NOW" else "YOUR BEST  •  ${precision(best)}", 16)
                }
            }
            if (rival != null && rival >= 0) {
                val passed by remember(r) { derivedStateOf { model.elapsedMs.longValue >= rival } }
                Label(if (passed) "GHOST TAPPED" else "RACING GHOST", 17)
            }
            if (settings.jumpScares && r.ghost != null) {
                val spot = r.ghost.spot
                Box(Modifier.fillMaxWidth().weight(1f).padding((16 * k).dp),
                    contentAlignment = BiasAlignment(spot.x, spot.y)) {
                    Ghost(r.ghost, model.elapsedMs, settings.reduced, Modifier.size((132 * k).dp))
                }
            }
        }
        if (settings.jumpScares && r.ghost != null)
            DistractionOverlay(r.ghost, model.elapsedMs, settings.reduced)
        if (r.trick == Trick.PLAIN) {
            val nervous by remember(p.run.combo) { derivedStateOf {
                timer.longValue <= 2_000_000 + p.run.combo.coerceAtMost(4) * 600_000L
            } }
            val still = settings.reduced || !ValueAnimator.areAnimatorsEnabled()
            Column(Modifier.align(Alignment.BottomCenter), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().height((340 * k).dp).clipToBounds()) {
                    // Move one cached layer without measuring the screen on every frame.
                    Column(Modifier.graphicsLayer {
                        val fraction = (timer.longValue / (r.curve.startMs * 1000f)).coerceIn(0f, 1f)
                        if (!still && p.run.combo > 0) {
                            rotationZ = kotlin.math.sin(timer.longValue / 53000f) * p.run.combo.coerceAtMost(4)
                        }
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
internal fun Digits(height: Int, value: () -> String) {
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
