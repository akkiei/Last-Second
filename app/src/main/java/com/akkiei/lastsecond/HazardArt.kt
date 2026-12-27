package com.akkiei.lastsecond

import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import com.akkiei.lastsecond.game.Trick
import com.akkiei.lastsecond.game.Trick.*

// All finish edges use the same normalized distance as the scoring clock.
internal fun DrawScope.drawHazard(t: Trick, p: Float) {
    val left = 1 - p
    val white = Color.White
    val steel = Color(0xff8393b0)
    val lime = Color(0xff8be041)
    fun disk(x: Float, y: Float, r: Float, c: Color) {
        drawCircle(ink, r, Offset(x,y))
        drawCircle(c, r - 4, Offset(x,y))
    }
    fun box(x: Float,y: Float,w: Float,h: Float,c: Color,r: Float=8f) {
        bar(ink,x,y,w,h,r)
        bar(c,x+4,y+4,w-8,h-8,(r-4).coerceAtLeast(0f))
    }
    fun shape(c: Color,vararg coords: Float) {
        val path = Path().apply {
            moveTo(coords[0],coords[1])
            for (i in 2 until coords.size step 2) lineTo(coords[i],coords[i+1])
            close()
        }
        drawPath(path,c)
        drawPath(path,ink,style=Stroke(4f, join=StrokeJoin.Round))
    }
    when (t) {
        BOMB_SQUAD -> {
            box(138f,29f,64f,42f,steel)
            disk(170f,156f,112f,Color(0xff423e58))
            drawArc(white,210f,40f,false,Offset(80f,66f),Size(180f,180f),style=Stroke(8f,cap=StrokeCap.Round))
            box(75f,137f,190f,48f,ink)
            bar(red,85f,146f,170*left,30f,0f)
            bar(white,81f,132f,4f,58f,2f)
            for (i in 1..9) bar(ink,85f+i*17,146f,2f,10f,0f)
            shape(yellow,174f,69f,147f,101f,166f,101f,160f,124f,193f,89f,173f,89f)
        }
        EMERGENCY_BRAKE -> {
            box(294f,56f,42f,169f,red)
            repeat(4) { bar(white,298f,70f+it*39,34f,14f,0f) }
            bar(ink,0f,225f,340f,10f,3f)
            translate(294f-171*left,0f) {
                box(-101f,135f,70f,49f,white,19f)
                bar(ink,-66f,136f,5f,44f,0f)
                box(-120f,166f,120f,44f,blue,13f)
                bar(yellow,-20f,175f,15f,9f,3f)
                for (x in listOf(-92f,-29f)) disk(x,208f,17f,steel)
            }
        }
        SHARK_ATTACK -> {
            bar(blue,0f,157f,340f,94f,28f)
            val feet = 216 + 47*p
            translate(feet,0f) {
                disk(53f,129f,19f,yellow)
                box(0f,139f,52f,18f,red)
                drawLine(ink,Offset(38f,144f),Offset(16f,116f),7f,StrokeCap.Round)
            }
            translate(feet-107*left,0f) {
                shape(steel,-105f,180f,-69f,137f,-77f,84f,-26f,137f,-2f,153f,-32f,184f)
                disk(-34f,148f,8f,white)
                shape(white,-12f,165f,-33f,182f,-62f,165f)
            }
        }
        GUILLOTINE -> {
            for (x in listOf(70f,250f)) box(x,12f,20f,270f,steel)
            disk(170f,232f,58f,lime)
            disk(170f,232f,46f,red)
            for (i in -1..1) bar(ink,166f+i*18,227f+i*6,6f,12f,3f)
            translate(0f,174f-107*left) {
                box(87f,-57f,166f,57f,white,4f)
                box(87f,-57f,166f,26f,steel,4f)
                for (x in listOf(102f,236f)) drawCircle(ink,5f,Offset(x,-44f))
            }
        }
        BALLOON_BURST -> {
            val r = 31 + 82*p
            val hub = Offset(170f,134f)
            drawCircle(ink,115f,hub,style=Stroke(4f,pathEffect=PathEffect.dashPathEffect(floatArrayOf(10f,8f))))
            drawLine(ink,hub,Offset(170f,289f),3f)
            disk(170f,134f,r,red)
            drawCircle(white,r*.14f,hub-Offset(r*.42f,r*.41f))
        }
        RISING_WATER -> {
            box(78f,39f,184f,234f,white,15f)
            val y = 51f + 194*left
            bar(blue,84f,y,172f,266f-y,4f)
            bar(ink,66f,41f,208f,10f,4f)
            repeat(5) { bar(ink,84f,74f+it*40,25f,4f,0f) }
            for(i in 1..3) drawCircle(white,5f,Offset(135f+i*28,y+(266-y)*i/4))
        }
        ALIEN_ABDUCTION -> {
            shape(Color(0xffffed92),116f,73f,224f,73f,272f,285f,68f,285f)
            disk(170f,54f,48f,lime)
            box(68f,46f,204f,42f,steel,21f)
            repeat(5) { disk(98f+36*it,66f,10f,yellow) }
            translate(170f,88f+118*left) {
                for(x in listOf(-31f,31f)) box(x-7,0f,14f,34f,yellow)
                box(-43f,14f,86f,60f,white,21f)
                for(x in listOf(-19f,19f)) drawCircle(ink,7f,Offset(x,34f))
                box(-28f,45f,56f,29f,pink,13f)
                for(x in listOf(-11f,11f)) drawCircle(ink,4f,Offset(x,59f))
            }
        }
        MAGNETIC_PULL -> {
            for (side in listOf(-1f,1f)) scale(side,1f,Offset(170f,150f)) {
                translate(170-91*left,0f) {
                    drawArc(ink,90f,180f,false,Offset(-100f,90f),Size(120f,120f),style=Stroke(39f))
                    drawArc(if(side>0) red else blue,90f,180f,false,Offset(-100f,90f),Size(120f,120f),style=Stroke(30f))
                    for (y in listOf(70f,190f)) box(-44f,y,44f,40f,white,3f)
                }
            }
        }
        BLACK_HOLE -> {
            val hub = Offset(170f,150f)
            drawCircle(white,52f,hub)
            drawCircle(ink,46f,hub)
            rotate(400*p, hub) {
                translate(216+68*left,150f) {
                    shape(yellow,31f,-9f,51f,0f,31f,9f)
                    shape(red,16f,0f,37f,-21f,37f,21f)
                    box(0f,-13f,36f,26f,white,12f)
                    drawCircle(blue,5f,Offset(16f,0f))
                }
            }
        }
        LAST_FLAME -> {
            val y = 261f-166*left
            bar(ink,124f,y,92f,266f-y,4f)
            bar(white,129f,y,82f,261f-y,0f)
            bar(red,124f,y-3,92f,3f,1f)
            bar(ink,167f,y-31,6f,33f,2f)
            shape(red,148f,y-42,170f,y-85,192f,y-42,170f,y-21)
            drawCircle(yellow,10f,Offset(170f,y-42))
            bar(ink,98f,261f,144f,16f,8f)
        }
        else -> error("Unknown hazard $t")
    }
}
