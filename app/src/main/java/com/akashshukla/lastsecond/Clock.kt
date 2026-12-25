package com.akashshukla.lastsecond

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale

@Composable
fun Clock(celebrate: Boolean, modifier: Modifier, nervous: Boolean = true, lost: Boolean = false) {
    Canvas(modifier) {
        scale(size.minDimension / 200f, pivot = Offset.Zero) {
            fun line(a: Offset, b: Offset, w: Float = 6f) =
                drawLine(ink, a, b, w, StrokeCap.Round)
            for (side in listOf(-1, 1)) {
                val hand = Offset(100f + 84 * side, if (celebrate) 43f else 100f - side * 28)
                line(Offset(100f + 52 * side, 100f), hand, 8f)
                drawCircle(ink, 13f, hand)
                drawCircle(Color.White, 8f, hand)
                val foot = Offset(100f + 49 * side, if (celebrate) 165f else 175f - side * 9)
                line(Offset(100f + 20 * side, 139f), foot, 9f)
                rotate(side * -24f, foot) {
                    drawOval(Color.White, foot - Offset(17f, 10f), Size(34f, 20f))
                    drawOval(ink, foot - Offset(17f, 10f), Size(34f, 20f), style = Stroke(5f))
                }
            }
            rotate(if (celebrate) 8f else -10f, Offset(100f, 100f)) {
                line(Offset(100f, 20f), Offset(100f, 40f), 11f)
                line(Offset(90f, 17f), Offset(110f, 17f), 15f)
                drawCircle(Color.White, 62f, Offset(100f, 100f))
                drawArc(red, -90f, 58f, true, Offset(38f, 38f), Size(124f, 124f))
                drawCircle(ink, 62f, Offset(100f, 100f), style = Stroke(7f))
                repeat(12) {
                    rotate(it * 30f, Offset(100f, 100f)) { line(Offset(100f, 42f), Offset(100f, 48f), 3f) }
                }
                for (x in listOf(82f, 118f)) {
                    if (celebrate) {
                        drawOval(Color(0xffff9f93), Offset(x - 10, 109f), Size(20f, 9f))
                    } else if (nervous && !lost) {
                        val side = if (x < 100) -1 else 1
                        line(Offset(x - side * 6, 70f), Offset(x + side * 8, 76f), 4f)
                    }
                    if (lost) {
                        line(Offset(x-7, 83f), Offset(x+7, 99f))
                        line(Offset(x+7, 83f), Offset(x-7, 99f))
                    } else if (!nervous) {
                        drawCircle(ink, 6f, Offset(x, 93f))
                    } else if (celebrate) {
                        drawArc(ink, 180f, 180f, false, Offset(x - 9, 83f), Size(18f, 22f),
                            style = Stroke(6f, cap = StrokeCap.Round))
                    } else {
                        drawOval(ink, Offset(x - 6, 81f), Size(13f, 25f))
                        drawCircle(Color.White, 2.5f, Offset(x + 2, 87f))
                        line(Offset(x - 8, if (x < 100) 76f else 68f),
                            Offset(x + 8, if (x < 100) 68f else 76f), 4f)
                    }
                }
                drawArc(ink, if (celebrate || !nervous) 0f else 180f, 180f, true,
                    Offset(81f, if (celebrate || !nervous) 94f else 114f), Size(38f, 39f))
            }
        }
    }
}
