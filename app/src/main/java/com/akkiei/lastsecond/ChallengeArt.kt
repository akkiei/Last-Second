package com.akkiei.lastsecond

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalResources
import com.akkiei.lastsecond.game.*
import com.akkiei.lastsecond.game.Trick.*
import kotlin.math.*

private val paper = Color.White
private val gold = Color(0xffffca20)
private val sea = Color(0xff60e6da)

val Round.backdrop: Color get() = when (trick.family) {
    Family.CLASSIC -> yellow
    Family.TIME -> blue
    Family.VISIBILITY -> ink
    Family.DECEPTION -> pink
    Family.MOTION -> sea
    Family.TARGET -> Color(0xffffab50)
    Family.CONTACT -> when (trick) {
        EGG_DROP, SHARK_ATTACK, ALIEN_ABDUCTION -> Color(0xff89e5fa)
        EMERGENCY_BRAKE, LAST_FLAME, BOMB_SQUAD -> Color(0xffffc477)
        BALLOON_BURST, GUILLOTINE, MAGNETIC_PULL -> Color(0xff7de7c1)
        FIST_BUMP -> Color(0xffffcf54)
        else -> Color(0xffcfbbff)
    }
    Family.VISUAL -> Color(0xffc4b1ff)
}

val Round.foreground get() = if (backdrop == blue || backdrop == ink) paper else ink

fun Round.instruction(): String = when (trick) {
    BLACKOUT -> "At ${formatTime(hideAtMs * 1000L)} the digits vanish. Count the remaining time in your head and tap just before zero."
    LAST_GLIMPSE -> "Start at ${formatTime(curve.startMs * 1000)}. You get one glimpse, then you finish by counting in your head."
    TARGET_TIME, MEMORY_TARGET -> "Your target is $target. " + trick.rule
    SWEET_SPOT -> "Aim for $window. " + trick.rule
    else -> trick.rule
}

fun Round.cue(): String = when (trick) {
    TARGET_TIME -> "STOP AT $target"
    SWEET_SPOT -> "ZONE  $window"
    BLACKOUT -> "Count from ${formatTime(hideAtMs * 1000L)}"
    else -> trick.cue
}

private class Brush(val paint: Paint) {
    fun DrawScope.word(s: String, x: Float, y: Float, h: Float, color: Color = ink, max: Float = 322f) {
        paint.color = color.toArgb()
        paint.textSize = h
        val width = paint.measureText(s)
        if (width > max) paint.textSize *= max / width
        drawContext.canvas.nativeCanvas.drawText(s, x, y - (paint.ascent()+paint.descent())/2, paint)
    }

    fun DrawScope.panel(x: Float, y: Float, w: Float, h: Float, color: Color, border: Float = 4f) {
        val pos = Offset(x-w/2, y-h/2)
        val bounds = Size(w,h)
        val radius = CornerRadius(minOf(24f, h/2))
        drawRoundRect(color, pos, bounds, radius)
        drawRoundRect(ink, pos, bounds, radius, style = Stroke(border))
    }

    fun DrawScope.digits(label: String, x: Float, y: Float, h: Float, color: Color) {
        if (label == "LATE") return word(label,x,y,h*.74f,color,h*2)
        paint.textSize = h
        paint.color = color.toArgb()
        val step = h * .59f
        val baseline = y - (paint.ascent()+paint.descent())/2
        for (i in 0..3) {
            val offset = when(i) { 0 -> -1.23f; 1 -> -.5f; 2 -> .23f; else -> 1.23f }
            drawContext.canvas.nativeCanvas.drawText(label,i,i+1,x+step*offset,baseline,paint)
        }
    }

    fun DrawScope.finishLine(y: Float) {
        drawRect(ink,Offset(20f,y),Size(300f,14f))
        repeat(15) { i ->
            drawLine(paper, Offset(22f+i*20,y+13),Offset(32f+i*20,y+1),6f)
        }
    }

    fun DrawScope.render(r: Round, us: Long, elapsed: Long, still: Boolean) {
        val t = r.trick
        val progress = (1 - us / (1000f*r.curve.startMs)).coerceIn(0f,1f)
        val angle = progress * PI.toFloat()
        val wave = angle * if (r.hard) 6 else 4
        val label = r.face(us)
        val fg = r.foreground
        val center = Offset(170f,150f)
        val late = us < 0 && !r.hidden(us)
        when (t) {
            FAKEOUT, IMPOSTER, SHELL_GAME -> {
                val count = r.decoys + 1
                val dy = if (count == 3) 91f else 58f
                val height = dy * .82f
                // Each pair travels around opposite sides of an ellipse during a swap.
                val swap = if (t == SHELL_GAME && !still) (progress * 3.6f).coerceAtMost(3f) else 0f
                val order = (0 until count).toMutableList()
                for (step in 0 until swap.toInt()) {
                    for (i in step%2 until count-1 step 2) java.util.Collections.swap(order,i,i+1)
                }
                for (i in order.indices) {
                    val slot = order[i]
                    val real = slot == r.realSlot
                    val side = if (i%2 == swap.toInt()%2) 1 else -1
                    val a = if (i+side in order.indices) (swap%1)*PI.toFloat() else 0f
                    val x = 170f + side*sin(a)*85
                    val y = 150f + (i-(count-1)/2f + side*(1-cos(a))/2)*dy
                    val w = if (t == SHELL_GAME) 142f else 184f
                    if (t == IMPOSTER) {
                        panel(x,y,w,height,paper)
                        drawCircle(ink,16f,Offset(x-64,y))
                        drawCircle(gold,12f,Offset(x-64,y))
                        drawLine(ink,Offset(x-64,y),Offset(x-64,y-8),3f)
                        drawLine(ink,Offset(x-64,y),Offset(x-58,y+3),3f)
                        if (real) {
                            val crown = Path().apply {
                                moveTo(x+49,y+10); lineTo(x+43,y-11); lineTo(x+54,y-3)
                                lineTo(x+61,y-17); lineTo(x+68,y-3); lineTo(x+79,y-11)
                                lineTo(x+73,y+10); close()
                            }
                            drawPath(crown,gold)
                            drawPath(crown,ink,style=Stroke(3f))
                        }
                    } else if (real) panel(x,y,w,height,paper,5f)
                    else drawRoundRect(ink,Offset(x-w/2,y-height/2),Size(w,height),CornerRadius(22f),
                        style=Stroke(2f,pathEffect=PathEffect.dashPathEffect(floatArrayOf(8f,6f))))
                    digits(r.face(us,slot),x,y,minOf(height*.72f,39f),ink)
                }
            }
            FALSE_FINISH -> {
                val fake = progress in .35f.. .54f || (r.hard && progress in .66f.. .78f)
                if (fake) digits("0.00",170f,82f,111f,red)
                panel(170f,199f,245f,118f,paper,6f)
                digits(label,170f,196f,78f,ink)
            }
            DECOY_TARGET -> {
                val stop = if (r.hard) 206f else 234f
                drawLine(ink, Offset(12f,150f),Offset(328f,150f),6f)
                for (x in listOf(73f,137f,260f,304f))
                    drawLine(ink.copy(alpha=.5f),Offset(x,93f),Offset(x,207f),6f)
                drawRect(ink,Offset(stop,70f),Size(14f,160f))
                repeat(8) { drawLine(paper,Offset(stop,84f+it*20),Offset(stop+14,74f+it*20),6f) }
                val x = 20f+(stop-20)*progress
                drawLine(red,Offset(x,48f),Offset(x,252f),5f)
                drawCircle(ink,12f,Offset(x,48f)); drawCircle(gold,8f,Offset(x,48f))
            }
            HOURGLASS -> {
                val shape = Path().apply {
                    moveTo(77f,29f); lineTo(263f,29f); lineTo(174f,150f)
                    lineTo(263f,271f); lineTo(77f,271f); lineTo(166f,150f); close()
                }
                drawPath(shape,paper)
                clipPath(shape) {
                    val h = 121*sqrt(1-progress)
                    drawRect(gold,Offset(70f,150-h),Size(200f,h))
                    if (!late) drawLine(gold,center,Offset(170f,271f),4f)
                    drawRect(gold,Offset(70f,150+121*sqrt(1-progress)),Size(200f,121f))
                }
                drawPath(shape,ink,style=Stroke(5f))
                for (y in listOf(26f,274f)) drawLine(ink,Offset(57f,y),Offset(283f,y),15f,StrokeCap.Round)
            }
            FUSE -> {
                fun point(v: Float) = Offset(30+280*v,150+44*sin(2*PI.toFloat()*v))
                for (i in 0 until 90) {
                    drawLine(if (i/90f < progress) ink.copy(alpha=.2f) else ink, point(i/90f),point((i+1)/90f),10f,StrokeCap.Round)
                }
                drawCircle(ink,17f,point(1f))
                drawCircle(red,10f,point(1f))
                val p = point(progress)
                repeat(8) { rotate(it*45f,p) { drawLine(red,p+Offset(0f,-15f),p+Offset(0f,-28f),4f,StrokeCap.Round) } }
                drawCircle(gold,13f,p); drawCircle(paper,7f,p)
            }
            EGG_DROP, FIST_BUMP, BUBBLE_POP, BOMB_SQUAD, EMERGENCY_BRAKE, SHARK_ATTACK,
            GUILLOTINE, BALLOON_BURST, RISING_WATER, ALIEN_ABDUCTION, MAGNETIC_PULL,
            BLACK_HOLE, LAST_FLAME -> drawContact(t, t.contactProgress(progress))
            FALLING_CLOCK -> {
                finishLine(278f)
                val p = Offset(170f,43+195*progress*progress)
                drawCircle(paper,38f,p); drawCircle(ink,38f,p,style=Stroke(5f))
                for (i in listOf(-1,1)) drawCircle(ink,5f,p+Offset(i*13f,-6f))
                drawCircle(ink,7f,p+Offset(0f,14f))
                drawLine(ink,p+Offset(-10f,-42f),p+Offset(10f,-42f),6f)
            }
            RADAR -> {
                drawCircle(ink,122f,center)
                drawCircle(sea,92f,center,style=Stroke(1.5f))
                drawCircle(sea,50f,center,style=Stroke(1.5f))
                repeat(32) { rotate(it*11.25f,center) { drawLine(paper,Offset(170f,34f),Offset(170f,43f),2f) } }
                drawLine(red,Offset(170f,11f),Offset(170f,82f),9f)
                rotate(progress*360,center) {
                    drawArc(sea.copy(alpha=.4f),-137f,47f,true,Offset(55f,35f),Size(230f,230f))
                    drawLine(sea,center,Offset(170f,35f),5f,StrokeCap.Round)
                }
                drawCircle(paper,9f,center)
            }
            CLOSING_WALLS -> {
                for (side in listOf(-1,1)) {
                    val edge = 170 + side*137*(1-progress)
                    val start = if (side < 0) 6f else edge
                    drawRect(ink,Offset(start,54f),Size(27+137*progress,192f))
                    drawRect(gold,Offset(edge+if (side<0) -14f else 0f,54f),Size(14f,192f))
                    repeat(8) { drawLine(ink,Offset(edge,64f+24*it),Offset(edge+side*14,78f+24*it),6f) }
                }
            }
            BOUNCER, PENDULUM, SHRINK, SPIN, SPOTLIGHT -> {
                val moving = !still
                when {
                    t == BOUNCER && moving -> {
                        val x = 170 + 71*sin(wave)
                        val y = 52+190*(1-abs((progress*6%2)-1))
                        digits(label,x,y,79f,ink)
                    }
                    t == PENDULUM && moving -> {
                        val a = sin(wave)*.55f
                        val p = Offset(170+155*sin(a),25+155*cos(a))
                        drawLine(ink,Offset(170f,25f),p,5f)
                        drawCircle(ink,10f,Offset(170f,25f))
                        panel(p.x,p.y,166f,89f,paper)
                        digits(label,p.x,p.y,60f,ink)
                    }
                    t == SHRINK && moving -> digits(label,170f,150f,146-progress*(if(r.hard) 89 else 72),ink)
                    t == SPIN && moving -> {
                        val turns = progress*if (r.hard) 4 else 3
                        val spin = if (progress >= .75f) 0f else ((turns%1)*1.6f).coerceAtMost(1f)*360
                        rotate(spin,center) { digits(label,170f,150f,98f,ink) }
                    }
                    t == SPOTLIGHT && moving -> {
                        val x = 170 + 98*sin(wave)
                        digits(label,170f,150f,120f,ink.copy(alpha=.18f))
                        val path = Path().apply { addOval(Rect(Offset(x,150f),if(r.hard) 70f else 89f)) }
                        drawPath(path,gold)
                        clipPath(path) { digits(label,170f,150f,120f,ink) }
                    }
                    else -> digits(label,170f,150f,128f,ink)
                }
            }
            else -> {
                val shifted = r.shifted(us)
                val freeze = r.has(FREEZE) && elapsed >= r.curve.stretches[0].durationMs &&
                    elapsed < r.curve.stretches.sumOf { it.durationMs }
                val banner = when {
                    freeze -> "Ⅱ   FROZEN"
                    t == MOVING_TARGET && progress < .38f -> "TARGET  " + formatTime((500 + (elapsed/320%5)*500)*1000)
                    t == MOVING_TARGET -> "LOCKED   ${r.target}"
                    t == SWEET_SPOT -> r.window
                    t == TARGET_TIME || t == REVERSE -> "TARGET   ${r.target}"
                    t == PULSE -> if ((elapsed / r.curve.stretches.first().durationMs).coerceAtMost(r.curve.stretches.size.toLong()) % 2 == 0L) "SLOW" else "FAST"
                    shifted && !r.hidden(us) -> "×${r.curve.finalSpeed.usPerMs/1000.0} SPEED"
                    else -> ""
                }
                if (banner.isNotEmpty()) {
                    panel(170f,36f,235f,55f,if (t==SWEET_SPOT) mint else paper)
                    word(banner,170f,35f,26f)
                }
                rotate(if (shifted && !still && !r.hidden(us)) -4f else 0f,center) {
                    digits(label,170f,150f,136f,if(t==SWEET_SPOT && us in 0..r.zoneMs*1000L) Color(0xff005b35) else fg)
                }
                if (t.family == Family.TIME) {
                    val speed = (us - r.curve.remainingUs(elapsed + 1)) / 1000f
                    val x = 51f + 238f * (speed / 1.8f).coerceIn(0f, 1f)
                    drawLine(ink,Offset(51f,263f),Offset(289f,263f),12f,StrokeCap.Round)
                    drawLine(gold,Offset(51f,263f),Offset(x,263f),7f,StrokeCap.Round)
                    drawCircle(ink,12f,Offset(x,263f))
                    drawCircle(paper,7f,Offset(x,263f))
                    word("−",25f,262f,22f,paper)
                    word("+",315f,262f,22f,paper)
                }
                if (t == FOG) {
                    repeat(14) {
                        val radius = progress*(if(r.hard) 75 else 61)
                        drawCircle(ink.copy(alpha=.72f),radius,Offset(15+it*24f, if(it%2==0) 116f else 185f))
                    }
                }
                if (t.family == Family.VISIBILITY) {
                    for (x in listOf(145f,195f)) {
                        drawCircle(paper,21f,Offset(x,269f)); drawCircle(ink,10f,Offset(x,265f))
                    }
                }
                if (t == SWEET_SPOT) {
                    val dist = (us/1_000_000f).coerceIn(0f,1f)
                    drawLine(ink,Offset(20f,265f),Offset(320f,265f),14f)
                    drawLine(mint,Offset(320-r.zoneMs*.3f,265f),Offset(320f,265f),14f)
                    drawCircle(ink,12f,Offset(320-300*dist,265f))
                }
            }
        }
        if (late && (t.family == Family.VISUAL || t.family == Family.CONTACT || t == DECOY_TARGET || t == FOG)) {
            panel(170f,150f,166f,86f,red)
            word("LATE",170f,150f,48f)
        }
    }
}

@Composable
fun ChallengeArt(r: Round, modifier: Modifier, reduced: Boolean, remaining: () -> Long, elapsed: () -> Long) {
    val resources = LocalResources.current
    val brush = remember(resources) {
        Brush(Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = resources.getFont(R.font.anton)
            textAlign = Paint.Align.CENTER
        })
    }
    Canvas(modifier) {
        val factor = minOf(size.width/340, size.height/300)
        translate((size.width - 340*factor)/2, (size.height - 300*factor)/2) {
            scale(factor, pivot=Offset.Zero) {
                with(brush) { render(r,remaining(),elapsed(),reduced) }
            }
        }
    }
}
