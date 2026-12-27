package com.akkiei.lastsecond

import android.animation.ValueAnimator
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.dp
import com.akkiei.lastsecond.game.JumpScare
import com.akkiei.lastsecond.game.ScareVisual.*
import kotlin.math.*

@Composable
internal fun DistractionOverlay(cue: JumpScare, elapsed: LongState, reduced: Boolean) {
    val still = reduced || !ValueAnimator.areAnimatorsEnabled()
    val shown by remember(cue, elapsed) { derivedStateOf { cue.visible(elapsed.longValue) } }
    if (!shown) return
    val effect = cue.visual
    val overlay = Modifier.fillMaxSize().zIndex(3f)
    when (effect) {
        GAME_OVER, CONGRATS, FALSE_TAP, COUNTDOWN -> {
            val count by remember(cue) { derivedStateOf {
                if (elapsed.longValue - cue.atMs < 740) "2" else "1"
            } }
            val words = when (effect) {
                GAME_OVER -> "GAME OVER"
                CONGRATS -> "PERFECT!"
                FALSE_TAP -> "TAP ✓"
                else -> count
            }
            Box(overlay, contentAlignment = Alignment.Center) {
                Label(words, 43, Modifier.rotate(-7f).background(ink, RoundedCornerShape(14.dp))
                    .padding(horizontal=18.dp, vertical=8.dp), true, if (effect == GAME_OVER) red else yellow)
            }
        }
        LIGHTS_OUT -> Box(overlay.background(ink.copy(alpha=if (still) .55f else .98f)))
        CRACKS, HEARTBEAT, HAND -> Canvas(overlay) {
            val p = if (still) .5f else (elapsed.longValue-cue.atMs).toFloat()/cue.duration
            val w = size.width
            val h = size.height
            when (effect) {
                CRACKS -> {
                    val hit = Offset(w * (if(cue.spot.x > 0) .78f else .22f),h*.42f)
                    repeat(11) { i ->
                        val a = i * 2.4f
                        val dir = Offset(cos(a),sin(a))
                        var point = hit
                        repeat(5) { j ->
                            val end = point + dir * (w*.13f * min(1f,p*3)) +
                                Offset(-dir.y,dir.x) * (sin(i*12f+j)*w*.045f)
                            drawLine(ink,point,end,w*.008f)
                            drawLine(Color.White,point,end,w*.002f)
                            point = end
                        }
                    }
                }
                HEARTBEAT -> {
                    val pulse = if (still) .6f else abs(sin(PI.toFloat()*(2*p+3*p*p)))
                    drawRect(Brush.radialGradient(listOf(Color.Transparent, red.copy(alpha=.2f+.45f*pulse)),
                        center, h*.56f))
                    translate(w*.5f,h*.64f) {
                        val r = w*(.05f+.03f*pulse)
                        rotate(45f,Offset.Zero) {
                            drawRect(red,Offset(-r,-r),Size(2*r,2*r))
                            drawCircle(red,r,Offset(0f,-r))
                            drawCircle(red,r,Offset(-r,0f))
                        }
                    }
                }
                HAND -> {
                    val reach = sin(PI.toFloat()*p)
                    translate(w*(if (cue.spot.x>0) .72f else .28f),h*(1.25f-.69f*reach)) {
                        scale(w/340f, pivot=Offset.Zero) {
                            bar(ink,-36f,0f,72f,800f,26f)
                            bar(Color(0xff7150ad),-28f,22f,56f,780f,20f)
                            for (i in -2..2) rotate(i*16f, Offset.Zero) {
                                val y = -114f+abs(i)*18
                                bar(ink,-12f,y,24f,36-y,12f)
                                bar(mint,-6f,y+6,12f,22f,6f)
                            }
                            drawCircle(ink,48f,Offset.Zero)
                            drawCircle(red,16f,Offset.Zero)
                            drawCircle(ink,8f,Offset.Zero)
                        }
                    }
                }
                else -> Unit
            }
        }
        else -> Unit
    }
}
