package com.akkiei.lastsecond

import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import com.akkiei.lastsecond.game.Trick

// Coordinates refer to the outside of each silhouette, including the ink outline.
internal fun DrawScope.drawContact(trick: Trick, closed: Float) {
    when (trick) {
        Trick.EGG_DROP -> eggDrop(158f * (1 - closed))
        Trick.FIST_BUMP -> {
            val halfGap = 109f * (1 - closed)
            glove(170 - halfGap, red)
            scale(-1f, 1f, Offset(170f, 150f)) { glove(170 - halfGap, blue) }
        }
        Trick.BUBBLE_POP -> bubble(32 + 76 * closed)
        else -> drawHazard(trick, closed)
    }
}

internal fun DrawScope.bar(c: Color, x: Float, y: Float, w: Float, h: Float, r: Float) =
    drawRoundRect(c, Offset(x,y), Size(w,h), CornerRadius(r))

private fun DrawScope.eggDrop(gap: Float) {
    val lip = 247f
    bar(ink, 210f, lip + 3, 120f, 20f, 10f)
    bar(Color(0xffff8547), 250f, lip + 8, 74f, 10f, 5f)
    bar(ink, 54f, lip, 188f, 44f, 22f)
    bar(Color(0xff515373), 60f, lip + 6, 176f, 30f, 15f)
    bar(ink, 41f, lip, 214f, 13f, 6f)
    bar(Color.White, 80f, lip + 19, 40f, 5f, 3f)
    translate(148f, lip - gap) {
        for (side in listOf(-1, 1)) {
            bar(Color.White, side * 48f - 2, -79f, 4f, 27f, 2f)
            bar(Color.White, side * 59f - 2, -55f, 4f, 15f, 2f)
        }
        val shell = Path().apply {
            moveTo(0f,-3f)
            cubicTo(-66f,-3f,-30f,-84f,0f,-84f)
            cubicTo(30f,-84f,66f,-3f,0f,-3f)
            close()
        }
        drawPath(shell, Color(0xfffff5d9))
        drawPath(shell, ink, style=Stroke(6f))
        drawCircle(yellow, 22f, Offset(0f,-35f))
        for (x in listOf(-11f,11f)) bar(ink,x-3,-42f,6f,12f,3f)
        drawCircle(ink,4f,Offset(0f,-26f))
    }
}

private fun DrawScope.glove(edge: Float, color: Color) = translate(edge, 150f) {
    bar(ink,-175f,-31f,108f,69f,10f)
    bar(color,-175f,-25f,104f,57f,7f)
    bar(ink,-127f,-41f,49f,90f,11f)
    bar(Color.White,-121f,-35f,36f,78f,6f)
    bar(ink,-112f,-16f,6f,40f,3f)
    bar(ink,-95f,-60f,95f,112f,38f)
    bar(color,-89f,-54f,83f,100f,32f)
    bar(Color.White.copy(alpha=.72f),-67f,-44f,35f,8f,4f)
    bar(ink,-95f,9f,71f,51f,25f)
    bar(color,-89f,15f,59f,39f,20f)
    bar(color,-89f,-4f,19f,42f,8f)
    bar(ink.copy(alpha=.2f),-79f,41f,39f,8f,4f)
    bar(ink,-81f,-88f,51f,6f,3f)
    bar(ink,-64f,81f,28f,6f,3f)
}

private fun DrawScope.bubble(radius: Float) {
    val pin = Path().apply {
        moveTo(163f,24f)
        lineTo(177f,24f)
        lineTo(170f,75f)
        close()
    }
    drawPath(pin,ink)
    drawCircle(ink,16f,Offset(170f,18f))
    drawCircle(red,11f,Offset(170f,18f))
    drawCircle(Color.White,3f,Offset(166f,14f))
    val center = Offset(170f,183f)
    drawCircle(ink,radius,center)
    drawCircle(Brush.verticalGradient(listOf(Color(0xff70ecff),Color(0xfff9eaff),Color(0xffff87cc)),
        center.y-radius,center.y+radius),radius-5,center)
    val shine = radius * .76f
    drawArc(Color.White,199f,44f,false,center - Offset(shine,shine),
        Size(2*shine,2*shine),style=Stroke(radius*.10f,cap=StrokeCap.Round))
    drawCircle(Color.White,radius*.063f,center + Offset(.5f*radius,.49f*radius))
    for (side in listOf(-1,1)) {
        drawCircle(ink,radius*.07f,center + Offset(side*.25f*radius,0f))
    }
    drawCircle(ink,radius*.09f,center + Offset(0f,.14f*radius))
}
