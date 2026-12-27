package com.akkiei.lastsecond

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.akkiei.lastsecond.OutcomeStyle.*
import kotlin.math.*

private fun DrawScope.line(x: Float, y: Float, u: Float, v: Float, width: Float = 6f, color: Color = ink) =
    drawLine(color, Offset(x, y), Offset(u, v), width, StrokeCap.Round)

private fun DrawScope.arc(x: Float, y: Float, w: Float, h: Float, angle: Float, sweep: Float,
                          width: Float = 5f, color: Color = ink) =
    drawArc(color, angle, sweep, false, Offset(x-w, y-h), Size(w*2, h*2),
        style = Stroke(width, cap = StrokeCap.Round))

private fun DrawScope.star(x: Float, y: Float, radius: Float, color: Color, points: Int = 4) {
    val path = Path()
    repeat(2 * points) { i ->
        val angle = i * PI / points - PI / 2
        val r = if (i % 2 == 0) radius else radius * .43f
        val px = x + r * cos(angle).toFloat()
        val py = y + r * sin(angle).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, color)
}

@Composable
internal fun OutcomeClock(style: OutcomeStyle, modifier: Modifier, progress: () -> Float) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val t = progress()
            val pulse = sin(PI.toFloat() * t).coerceAtLeast(0f)
            val unit = min(size.width / 300f, size.height / 220f)
            translate(center.x, center.y) {
                scale(unit, Offset.Zero) {
                    val lift = when (style) {
                        GOOD -> 10f * pulse
                        AMAZING, PERFECT, EXACT -> 18f * 4 * t * (1 - t)
                        SAFE -> 6f * pulse
                        EARLY, LATE -> 12f * (1 - t)
                        else -> 0f
                    }
                    val shake = sin(24f * t) * (1 - t)
                    translate(if (style == LATE) shake * 12 else 0f, -lift) {
                        val squash = when (style) {
                            LATE -> 1f - .24f * pulse
                            SAFE -> 1f + .055f * pulse
                            else -> 1f
                        }
                        scale(1f, squash, Offset(0f, 85f)) {
                            limbs(style, t, pulse)
                            val tilt = style.tilt + if (style == CLOSE) 18f * shake else 0f
                            rotate(tilt, Offset.Zero) { face(style, t) }
                        }
                    }
                    accents(style, t, pulse)
                }
            }
        }
        if (style == EXACT) {
            Icon(painterResource(R.drawable.ic_challenges), null,
                Modifier.align(Alignment.TopStart).size((32 * LocalScale.current).dp)
                    .graphicsLayer {
                        val t = progress()
                        rotationZ = -15f + 22f * sin(t * PI.toFloat())
                        translationY = size.height * (1 - t)
                    }, tint = yellow)
        }
    }
}

private fun DrawScope.limbs(style: OutcomeStyle, t: Float, pulse: Float) {
    for (side in listOf(-1f, 1f)) {
        val y = style.handY + when (style) {
            EARLY -> -50f * (1 - t)
            GOOD, AMAZING -> -24f * side - 8f * pulse
            PERFECT, EXACT -> 50f * (1 - t)
            LATE -> -24f * side - 25f * (1 - t)
            CLOSE -> 20f * side
            SAFE -> -18f * pulse
            TIMEOUT -> 0f
        }
        val x = 85 * side
        line(47 * side, 5f, x, y, 8f)
        drawCircle(ink, 13f, Offset(x, y))
        drawCircle(Color.White, 8f, Offset(x, y))
        val foot = if (style.burst || style == AMAZING) 62f else 78f
        line(side * 21, 38f, side * 44, foot, 9f)
        translate(side * 44, foot) {
            rotate(-22 * side, Offset.Zero) {
                drawRoundRect(ink, Offset(-19f,-11f), Size(38f,22f), CornerRadius(11f))
                drawRoundRect(Color.White, Offset(-14f,-6f), Size(28f,12f), CornerRadius(6f))
            }
        }
    }
}

private fun DrawScope.face(style: OutcomeStyle, t: Float) {
    line(0f, -82f, 0f, -55f, 11f)
    line(-11f, -83f, 11f, -83f, 14f)
    drawCircle(ink, 66f, Offset.Zero)
    drawCircle(Color.White, 59f, Offset.Zero)
    drawArc(red, -90f, 54f, true, Offset(-59f,-59f), Size(118f,118f))
    repeat(12) { rotate(it * 30f, Offset.Zero) { line(0f,-58f,0f,-51f,3f) } }
    for (side in listOf(-1f, 1f)) {
        val x = side * 21
        when (style) {
            EARLY -> {
                line(x-7*side,-29f,x+8*side,-22f,4f)
                drawCircle(ink, 7f, Offset(x,-7f))
                drawCircle(Color.White, 2f, Offset(x+2,-9f))
            }
            SAFE -> arc(x,-11f,9f,6f,10f,160f)
            GOOD -> if (side < 0 || t < .32f) drawCircle(ink, 7f, Offset(x,-8f))
                else arc(x,-5f,10f,8f,195f,150f)
            AMAZING -> {
                drawCircle(ink, 11f, Offset(x,-8f))
                drawCircle(Color.White, 4f, Offset(x-3,-12f))
                drawCircle(Color.White, 2f, Offset(x+4,-5f))
            }
            PERFECT -> star(x,-8f,16f,ink,5)
            EXACT -> arc(x,-5f,10f,12f,190f,160f,7f)
            CLOSE -> {
                line(x+8*side,-18f,x-7*side,-9f,5f)
                line(x-7*side,-9f,x+8*side,-3f,5f)
            }
            LATE -> {
                line(x-7,-18f,x+7,-3f)
                line(x-7,-3f,x+7,-18f)
            }
            TIMEOUT -> {
                line(x-8,-8f,x+8,-8f,5f)
                line(x-7,-17f,x+6,-17f,3f)
            }
        }
        if (style == SAFE || style == GOOD || style == AMAZING || style.burst)
            drawOval(Color(0xffffa3a0), Offset(x*1.38f-9,6f), Size(18f,8f))
    }
    when (style) {
        EARLY -> {
            arc(0f,30f,15f,10f,198f,145f)
            val y = 3f + 14f * t * t
            line(-25f,y,-28f,y+9,6f,Color(0xff4796ff))
        }
        SAFE -> arc(0f,9f,14f,10f,20f,140f)
        GOOD -> arc(0f,7f,18f,15f,5f,155f)
        CLOSE -> repeat(4) {
            val y = if (it % 2 == 0) 21f else 14f
            line(-18f+it*9,y,-9f+it*9,35f-y,4f)
        }
        LATE -> arc(0f,30f,16f,13f,182f,176f,8f)
        TIMEOUT -> drawCircle(ink, 9f, Offset(0f,21f))
        else -> {
            drawArc(ink,0f,180f,true,Offset(-21f,-10f),Size(42f,43f))
            arc(0f,21f,11f,7f,50f,80f,5f,Color(0xffff7076))
        }
    }
}

private fun DrawScope.accents(style: OutcomeStyle, t: Float, pulse: Float) {
    val fg = style.foreground
    when (style) {
        EARLY, LATE -> {
            line(-100f,-92f,-90f,-70f)
            line(-118f,-72f,-102f,-61f)
        }
        SAFE -> translate(24f * (t-1), 0f) {
            arc(103f,-56f,11f,9f,205f,230f,4f)
            line(100f,-47f,88f,-47f,4f)
        }
        GOOD -> {
            star(104f,-81f,14f+6*pulse,fg)
            star(124f,-62f,7f+3*pulse,fg)
        }
        AMAZING, PERFECT, EXACT -> {
            val accent = if (style == PERFECT) Color(0xffef8121) else yellow
            for (side in listOf(-1f, 1f)) {
                star(side*(110+14*pulse),-8f,14f+4*pulse,accent)
                star(side*63,-81f,9f+5*pulse,Color.White)
                star(side*101,55f,8f+3*pulse,fg)
            }
            if (style == EXACT && t < 1f) repeat(22) { i ->
                val x = (if (i%2 == 0) 1 else -1) * (32f + (72 + i*17%41)*t)
                val y = 15f - (340 + i*19%116)*t + 375*t*t
                val color = when (i%3) { 0 -> mint; 1 -> yellow; else -> pink }
                rotate(i*79f + t*360, Offset(x,y)) {
                    line(x,y,x,y+7,4f,color.copy(alpha = (4*(1-t)).coerceAtMost(1f)))
                }
            }
        }
        CLOSE -> {
            line(100f,-90f,100f,-68f,8f)
            drawCircle(ink,4f,Offset(100f,-56f))
        }
        TIMEOUT -> repeat(2) { i ->
            val x = 78f + 24*i
            val y = -65f - 28*i + 32*(1-t)
            val w = 10f + i*6
            line(x,y,x+w,y,4f,fg)
            line(x+w,y,x,y+w,4f,fg)
            line(x,y+w,x+w,y+w,4f,fg)
        }
    }
}
