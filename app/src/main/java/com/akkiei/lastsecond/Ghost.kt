package com.akkiei.lastsecond

import android.animation.ValueAnimator
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LongState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import com.akkiei.lastsecond.game.JumpScare
import com.akkiei.lastsecond.game.ScareVisual
import kotlin.math.sin

@Composable
internal fun Ghost(cue: JumpScare, elapsed: LongState, reduced: Boolean, modifier: Modifier) {
    val still = reduced || !ValueAnimator.areAnimatorsEnabled()
    val body = remember {
        Path().apply {
            moveTo(16f, 45f)
            cubicTo(16f, -5f, 84f, -5f, 84f, 45f)
            cubicTo(99f, 26f, 103f, 62f, 86f, 65f)
            lineTo(89f, 89f)
            quadraticTo(87f, 97f, 70f, 82f)
            quadraticTo(50f, 108f, 30f, 82f)
            quadraticTo(11f, 98f, 11f, 89f)
            lineTo(14f, 65f)
            cubicTo(-3f, 62f, 1f, 26f, 16f, 45f)
            close()
        }
    }
    Canvas(modifier) {
        val now = elapsed.longValue
        if (!cue.visible(now)) return@Canvas
        val age = now - cue.atMs
        val amount = if (still) .72f else minOf(1f, age / 65f, (JumpScare.DURATION - age) / 110f)
        scale(size.minDimension / 100f * amount, pivot = center) {
            translate(center.x - 50, center.y - 50) {
                rotate(if (cue.spot.x > 0) -10f else 10f, Offset(50f, 50f)) {
                    val progress = if (still) .5f else age.toFloat() / cue.duration
                    when (cue.visual) {
                        ScareVisual.BATS -> bats(progress)
                        ScareVisual.CLAWS -> claws(progress)
                        ScareVisual.EYES -> watchingEyes(progress)
                        ScareVisual.WRAITH, ScareVisual.SCREAM, ScareVisual.CYCLOPS -> apparition(body, cue.visual)
                        else -> Unit
                    }
                }
            }
        }
    }
}

private val bone = Color(0xfffff4cf)
private val crimson = Color(0xfffc2045)

private fun DrawScope.apparition(body: Path, visual: ScareVisual) {
    val fill = when (visual) {
        ScareVisual.SCREAM -> bone
        ScareVisual.CYCLOPS -> Color(0xffa473ff)
        else -> Color(0xff30243f)
    }
    drawPath(body, fill)
    drawPath(body, ink, style = Stroke(5f, join = StrokeJoin.Round))
    if (visual == ScareVisual.CYCLOPS) {
        val eye = Offset(50f, 36f)
        drawCircle(ink, 23f, eye)
        drawCircle(bone, 19f, eye)
        drawCircle(crimson, 13f, eye)
        drawOval(ink, Offset(46f, 24f), Size(8f, 24f))
        drawCircle(Color.White, 3f, Offset(43f, 30f))
    } else {
        for (x in listOf(34f, 66f)) {
            rotate(if (x < 50) -28f else 28f, Offset(x, 34f)) {
                drawOval(ink, Offset(x - 9, 21f), Size(18f, 26f))
                drawCircle(crimson, 5f, Offset(x, 35f))
                drawCircle(bone, 2f, Offset(x, 34f))
            }
        }
    }
    if (visual == ScareVisual.SCREAM) {
        drawOval(ink, Offset(36f, 44f), Size(28f, 37f))
        drawOval(crimson, Offset(43f, 66f), Size(14f, 10f))
        return
    }
    val grin = Path().apply {
        moveTo(20f, 52f)
        quadraticTo(50f, 72f, 80f, 52f)
        quadraticTo(50f, 103f, 20f, 52f)
    }
    drawPath(grin, bone)
    drawPath(grin, ink, style = Stroke(3f, join = StrokeJoin.Round))
    for (x in 32..68 step 9) {
        val y = 62f - (x-50)*(x-50)*.011f
        drawLine(ink, Offset(x.toFloat(), y), Offset(x.toFloat(), y + 16), 2.5f)
    }
}

private fun DrawScope.bats(progress: Float) {
    val lift = 12f * sin(progress * 15f)
    val wing = Path().apply {
        moveTo(0f, 2f)
        quadraticTo(21f, -24f, 46f, -16f + lift)
        quadraticTo(32f, -9f, 32f, 9f)
        quadraticTo(21f, 3f, 15f, 18f)
        lineTo(0f, 11f)
        close()
    }
    fun bat(x: Float, y: Float, factor: Float) = translate(x, y) {
        scale(factor, pivot = Offset.Zero) {
            drawPath(wing, ink)
            scale(-1f, 1f, Offset.Zero) { drawPath(wing, ink) }
            drawOval(ink, Offset(-11f, -13f), Size(22f, 36f))
            drawLine(ink, Offset(-9f, -20f), Offset(-5f, -6f), 5f)
            drawLine(ink, Offset(9f, -20f), Offset(5f, -6f), 5f)
            for (dx in listOf(-5f, 5f)) drawCircle(crimson, 3f, Offset(dx, -3f))
        }
    }
    bat(25f, 26f - progress * 10, .44f)
    bat(77f, 83f - progress * 12, .4f)
    bat(50f, 58f - progress * 16, .94f)
}

private fun DrawScope.claws(progress: Float) {
    for (i in 0..2) {
        val length = ((progress - i * .08f) * 4).coerceIn(0f, 1f)
        val x = 57f + i * 17
        val y = 6f + i * 6
        val cut = Path().apply {
            moveTo(x, y)
            lineTo(x - 17 * length, y + 42 * length)
            lineTo(x - 50 * length, y + 78 * length)
            lineTo(x - 30 * length, y + 33 * length)
            close()
        }
        drawPath(cut, crimson)
        drawPath(cut, ink, style = Stroke(4f, join = StrokeJoin.Round))
    }
}

private fun DrawScope.watchingEyes(progress: Float) {
    val gaze = 5f * sin(progress * 7f)
    for (x in listOf(28f, 72f)) {
        rotate(if (x < 50) 24f else -24f, Offset(x, 50f)) {
            drawOval(ink, Offset(x - 24, 30f), Size(48f, 40f))
            drawOval(crimson, Offset(x - 19, 37f), Size(38f, 26f))
            drawOval(ink, Offset(x + gaze - 5, 36f), Size(10f, 28f))
            drawCircle(bone, 3f, Offset(x + gaze - 3, 44f))
        }
    }
}
