package com.akkiei.lastsecond

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import androidx.core.view.drawToBitmap
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.akkiei.lastsecond.game.*
import org.junit.Assert.assertFalse
import org.junit.Test

class ScareTest {
    @Test fun interruptionsAppearAndLeaveTheClockUnchanged() {
        val device = InstrumentationRegistry.getInstrumentation()
        val elapsed = mutableLongStateOf(0L)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.setContent {
                    Column(Modifier.fillMaxSize().background(yellow).safeDrawingPadding()) {
                        for (row in ScareVisual.entries.drop(6).chunked(2)) {
                            Row(Modifier.weight(1f)) {
                                for (visual in row) {
                                    Box(Modifier.weight(1f).fillMaxHeight().padding(3.dp).clipToBounds()
                                        .background(mint), contentAlignment = Alignment.Center) {
                                        androidx.compose.runtime.CompositionLocalProvider(LocalScale provides .44f) {
                                            Label("1.52", 62, color=ink)
                                            DistractionOverlay(JumpScare(50L, GhostSpot.HIGH_LEFT, visual,
                                                ScareSound.HISS), elapsed, false)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            fun snapshot(time: Long): Bitmap {
                scenario.onActivity { elapsed.longValue = time }
                device.waitForIdleSync()
                SystemClock.sleep(180)
                lateinit var bitmap: Bitmap
                scenario.onActivity { bitmap = it.window.decorView.drawToBitmap() }
                return bitmap
            }
            val before = snapshot(0)
            val during = snapshot(260)
            val after = snapshot(1700)
            for (i in 0..7) {
                val w = before.width / 2
                val h = before.height / 4
                fun cell(b: Bitmap) = Bitmap.createBitmap(b, i%2*w+12, i/2*h+h/5, w-24, h*3/5)
                assertFalse("No overlay $i",cell(before).sameAs(cell(during)))
                org.junit.Assert.assertTrue("Overlay remained $i",cell(before).sameAs(cell(after)))
            }
            scenario.onActivity {
                it.cacheDir.resolve("interruptions.png").outputStream().use { out ->
                    during.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
            }
        }
    }

    @Test fun everyVisualAppearsAndClears() {
        val device = InstrumentationRegistry.getInstrumentation()
        val elapsed = mutableLongStateOf(0L)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.setContent {
                    Box(Modifier.fillMaxSize().background(yellow), contentAlignment = Alignment.Center) {
                        Column(Modifier.fillMaxWidth().aspectRatio(1.5f)) {
                            for (row in ScareVisual.entries.take(6).chunked(3)) {
                                Row(Modifier.weight(1f)) {
                                    for (visual in row) {
                                        val cue = JumpScare(0, GhostSpot.HIGH_LEFT, visual, ScareSound.WAIL)
                                        Ghost(cue, elapsed, false, Modifier.weight(1f).aspectRatio(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            fun capture(ms: Long): Bitmap {
                scenario.onActivity { elapsed.longValue = ms }
                device.waitForIdleSync()
                SystemClock.sleep(120)
                lateinit var sheet: Bitmap
                scenario.onActivity {
                    val frame = it.window.decorView.drawToBitmap()
                    val h = frame.width * 2 / 3
                    sheet = Bitmap.createBitmap(frame, 0, (frame.height - h) / 2, frame.width, h)
                }
                return sheet
            }
            val active = capture(210)
            val cleared = capture(JumpScare.DURATION)
            val side = active.width / 3
            for (visual in ScareVisual.entries.take(6)) {
                val x = (visual.ordinal % 3) * side
                val y = (visual.ordinal / 3) * side
                assertFalse(visual.name, Bitmap.createBitmap(active, x, y, side, side)
                    .sameAs(Bitmap.createBitmap(cleared, x, y, side, side)))
            }
            scenario.onActivity {
                it.cacheDir.resolve("scares.png").outputStream().use { out ->
                    active.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
            }
        }
    }
}
