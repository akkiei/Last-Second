package com.akkiei.lastsecond

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.view.drawToBitmap
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.akkiei.lastsecond.game.*
import com.akkiei.lastsecond.game.Result
import com.akkiei.lastsecond.game.Run
import org.junit.Assert.*
import org.junit.Test

class OutcomeTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    private fun sample(us: Long?): Play {
        val rating = us?.let(::judge) ?: Rating.LATE
        val result = Result(us, rating, rating.points)
        return Play(Round(4, Trick.PLAIN, TimeCurve(5000)), Phase.RESULT, Run().after(rating),
            result, 0, 0, null, false, needsNextButton = true, stoppedAt = us?.let { 5000L - it / 1000 })
    }

    @Test fun showAllResultsAndTargetPractice() {
        val samples = listOf(1420000L, 680000L, 210000L, 80000L, 20000L, 0L, -12000L, -180000L, null)
        val current = mutableStateOf(sample(samples.first()))
        val reduced = mutableStateOf(true)
        val sheet = Bitmap.createBitmap(1350, 3000, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet)
        canvas.drawColor(0xfff6f4ee.toInt())
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity {
                it.setContent {
                    val play = current.value
                    MaterialTheme {
                        BoxWithConstraints(Modifier.fillMaxSize()
                            .background(play.result!!.outcomeStyle().background).safeDrawingPadding()) {
                            val k = minOf(maxWidth.value / 390, maxHeight.value / 800, 1.6f)
                            CompositionLocalProvider(LocalScale provides k) {
                                Outcome(play, Settings(reduced = reduced.value), {}, {})
                            }
                        }
                    }
                }
            }
            fun contains(node: android.view.accessibility.AccessibilityNodeInfo?, text: String): Boolean {
                if (node == null) return false
                return node.text?.toString() == text || (0 until node.childCount).any { contains(node.getChild(it), text) }
            }
            fun expect(text: String) {
                val end = SystemClock.uptimeMillis() + 3000
                do {
                    val root = instrumentation.uiAutomation.rootInActiveWindow
                    if (contains(root, text)) return
                    SystemClock.sleep(50)
                } while (SystemClock.uptimeMillis() < end)
                fail("Missing $text")
            }
            fun replayButton(node: AccessibilityNodeInfo? = instrumentation.uiAutomation.rootInActiveWindow): AccessibilityNodeInfo? {
                if (node == null || node.contentDescription?.toString() == "Slow replay at quarter speed") return node
                for (i in 0 until node.childCount) replayButton(node.getChild(i))?.let { return it }
                return null
            }
            val early = sample(1420000L)
            scenario.onActivity {
                current.value = early.copy(round = early.round.copy(trick = Trick.SPEED_SHIFT), bestGhost = 1763000L)
            }
            expect("343 ms CLOSER ON SPEED SHIFT")
            expect("WAIT A LITTLE LONGER")
            samples.forEachIndexed { index, us ->
                val play = sample(us)
                scenario.onActivity { current.value = play }
                expect(play.result!!.outcomeStyle().title)
                if (index == 0) expect("1.42")
                expect("NEXT ROUND")
                instrumentation.waitForIdleSync()
                assertEquals("Replay eligibility at $us", us != null && us in -100000L..100000L,
                    replayButton() != null)
                scenario.onActivity {
                    val image = it.window.decorView.drawToBitmap()
                    if (us == 20000L) {
                        it.cacheDir.resolve("slow-replay.png").outputStream().use { out ->
                            image.compress(Bitmap.CompressFormat.PNG, 100, out)
                        }
                    }
                    val w = minOf(432, 980 * image.width / image.height)
                    val h = w * image.height / image.width
                    val x = index % 3 * 450 + (450 - w) / 2
                    val y = index / 3 * 1000 + (1000 - h) / 2
                    canvas.drawBitmap(image, null, Rect(x,y,x+w,y+h), paint)
                    image.recycle()
                }
            }
            scenario.onActivity {
                it.cacheDir.resolve("outcome-sheet.png").outputStream().use { out ->
                    sheet.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                sheet.recycle()
                reduced.value = false
            }
            scenario.onActivity { current.value = sample(20000L) }
            expect("PERFECT!")
            var button = checkNotNull(replayButton())
            while (!button.isClickable) button = checkNotNull(button.parent)
            assertTrue(button.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            expect("YOUR TAP  •  ¼×")
            expect("TAP")
            instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
            expect("NEXT ROUND")
            // Exercise each animated drawing path, including a boosted Perfect.
            for (us in samples) {
                val play = sample(us)
                scenario.onActivity {
                    current.value = if (us == 20000L) play.copy(
                        run = play.run.copy(combo = 2), result = play.result!!.copy(points = 200)
                    ) else play
                }
                expect(play.result!!.outcomeStyle().title)
                if (us == 20000L) expect("+200 PTS   •   COMBO ×2")
                SystemClock.sleep(if (us == 0L) 1150 else 800)
                expect("NEXT ROUND")
            }
            scenario.onActivity {
                current.value = sample(0L).copy(round = Round(3, Trick.SWEET_SPOT, TimeCurve(5000),
                    practice = true, targetMs = 1500))
            }
            expect("ON TARGET!")
            expect("TRY AGAIN")
            expect("COLLECTION")
            SystemClock.sleep(1150)
            expect("PRACTICE")
        }
    }
}
