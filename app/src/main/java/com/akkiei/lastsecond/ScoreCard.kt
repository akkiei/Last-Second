package com.akkiei.lastsecond

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.widget.Toast
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withSave
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.*

data class CardScore(val day: Long, val score: Int, val closest: Long?, val rounds: Int,
                     val perfects: Int, val daily: Boolean, val continued: Boolean = false, val duel: Boolean = false)

private const val DARK = 0xff17131f.toInt()
private const val GOLD = 0xffffcb1f.toInt()
private const val GREEN = 0xff2be3a2.toInt()
private const val ORANGE = 0xffff4b2e.toInt()

// All artwork stays local. The same clock and type are used for the store assets.
class PosterArt(context: Context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val title = context.resources.getFont(R.font.anton)
    private val body = context.resources.getFont(R.font.barlow_bold)

    private fun Canvas.text(value: String, x: Float, y: Float, height: Float, max: Float,
                            color: Int = DARK, bold: Boolean = false) {
        paint.apply {
            typeface = if (bold) title else body
            textSize = height
            textAlign = Paint.Align.CENTER
            this.color = color
            if (measureText(value) > max) textSize *= max / measureText(value)
        }
        drawText(value,x,y-(paint.ascent()+paint.descent())/2,paint)
    }

    private fun Canvas.clock(x: Float, y: Float, radius: Float) = withSave {
        translate(x,y)
        scale(radius/100,radius/100)
        rotate(-12f)
        paint.color = DARK
        drawRoundRect(-11f,-121f,11f,-94f,4f,4f,paint)
        drawRoundRect(-32f,-140f,32f,-115f,7f,7f,paint)
        drawCircle(0f,0f,100f,paint)
        paint.color = Color.WHITE
        drawCircle(0f,0f,90f,paint)
        paint.color = ORANGE
        drawArc(-90f,-90f,90f,90f,-90f,67f,true,paint)
        paint.color = DARK
        paint.strokeWidth = 5f
        paint.strokeCap = Paint.Cap.ROUND
        repeat(12) {
            drawLine(0f,-88f,0f,-78f,paint)
            rotate(30f)
        }
        for (side in listOf(-1,1)) {
            drawOval(side*28f-10,-20f,side*28f+10,12f,paint)
            drawLine(side*17f,-42f,side*42f,-28f,paint)
        }
        drawOval(-14f,29f,14f,55f,paint)
    }

    fun icon() = createBitmap(512,512).also {
        Canvas(it).apply { drawColor(GOLD); clock(256f,290f,190f) }
    }

    fun feature() = createBitmap(1024, 500, hasAlpha = false).also {
        Canvas(it).apply {
            drawColor(GOLD)
            paint.color = 0xffff9a1a.toInt()
            drawRect(0f,412f,1024f,500f,paint)
            clock(272f,263f,148f)
            withSave {
                rotate(-6f,650f,235f)
                text("LAST",650f,134f,138f,440f,bold=true)
                text("SECOND",650f,287f,143f,440f,bold=true)
            }
        }
    }

    fun card(result: CardScore) = createBitmap(1080,1350).also {
        Canvas(it).apply {
            drawColor(if (result.daily) GREEN else GOLD)
            paint.color = DARK
            drawRoundRect(50f,50f,1030f,1300f,65f,65f,paint)
            text("LAST SECOND",540f,163f,107f,850f,GOLD,true)
            val label = when {
                result.duel -> "FRIEND DUEL"
                result.daily -> "DAILY CHALLENGE"
                result.continued -> "CLASSIC  •  CONTINUED"
                else -> "CLASSIC"
            }
            text("$label    /    ${LocalDate.ofEpochDay(result.day)}",540f,277f,43f,870f,Color.WHITE)
            clock(540f,489f,125f)
            text(result.score.toString(),540f,765f,222f,850f,Color.WHITE,true)
            text("POINTS",540f,941f,46f,800f,GREEN)
            paint.color = 0xff362f41.toInt()
            drawRoundRect(102f,1002f,978f,1234f,36f,36f,paint)
            val items = listOf("ROUNDS" to result.rounds.toString(), "CLOSEST" to precision(result.closest),
                "PERFECTS" to result.perfects.toString())
            items.forEachIndexed { i, (name,value) ->
                val x = 249f+i*291
                text(name,x,1069f,36f,240f,GOLD)
                text(value,x,1150f,62f,255f,Color.WHITE,true)
            }
        }
    }
}

fun shareIntent(context: Context, result: CardScore): Intent {
    val folder = File(context.cacheDir,"cards").apply { mkdirs() }
    folder.listFiles()?.filter { System.currentTimeMillis()-it.lastModified() > 86400000 }?.forEach { it.delete() }
    val file = File.createTempFile("last-second-", ".png", folder)
    val image = PosterArt(context).card(result)
    try {
        file.outputStream().use { check(image.compress(Bitmap.CompressFormat.PNG,100,it)) }
    } finally { image.recycle() }
    val uri = FileProvider.getUriForFile(context,"${context.packageName}.scores",file)
    return Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM,uri)
        clipData = ClipData.newUri(context.contentResolver, "Last Second", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
}

@Composable
fun ShareScore(result: CardScore, withIcon: Boolean = false) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    TextButton(enabled = !busy, colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = ink), onClick = {
        busy = true
        scope.launch {
            try {
                val intent = withContext(Dispatchers.IO) { shareIntent(context,result) }
                context.startActivity(Intent.createChooser(intent,"Share score"))
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { Toast.makeText(context,"Couldn’t share this score",Toast.LENGTH_SHORT).show() }
            finally { busy = false }
        }
    }) {
        if (withIcon) ButtonGlyph(R.drawable.ic_share, 20)
        Label(if (busy) "PREPARING…" else "SHARE SCORE", if (withIcon) 17 else 20, color = ink)
    }
}
