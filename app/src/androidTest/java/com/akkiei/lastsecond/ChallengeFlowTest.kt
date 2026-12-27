package com.akkiei.lastsecond

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import androidx.core.view.drawToBitmap
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import android.os.SystemClock
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.akkiei.lastsecond.game.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class ChallengeFlowTest {
    @Test fun contactLessonsShowTapCueWithReducedMotion() {
        val device = InstrumentationRegistry.getInstrumentation()
        val sheet = Bitmap.createBitmap(1800, 4000, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        val rng = Random(50)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            Trick.challenges.filter { it.family == Family.CONTACT }.forEachIndexed { index, t ->
                val round = buildRound(t, 1, false, rng)
                scenario.onActivity { activity ->
                    activity.setContent {
                        MaterialTheme {
                            BoxWithConstraints(Modifier.fillMaxSize().background(round.backdrop).safeDrawingPadding()) {
                                val k = minOf(maxWidth.value / 390, maxHeight.value / 800, 1.6f)
                                CompositionLocalProvider(LocalScale provides k) {
                                    Lesson(round, true, {}, Mastery(), {})
                                }
                            }
                        }
                    }
                }
                device.waitForIdleSync()
                val end = SystemClock.uptimeMillis() + 3000
                fun contains(node: android.view.accessibility.AccessibilityNodeInfo?, label: String): Boolean {
                    if (node == null) return false
                    return node.text?.toString() == label || (0 until node.childCount).any { contains(node.getChild(it), label) }
                }
                fun visible(label: String) = contains(device.uiAutomation.rootInActiveWindow, label)
                while (!visible(round.title) && SystemClock.uptimeMillis() < end) SystemClock.sleep(50)
                assertTrue(round.title, visible(round.title))
                assertTrue(visible("TAP!"))
                scenario.onActivity {
                    val image = it.window.decorView.drawToBitmap()
                    val w = minOf(444, 996 * image.width / image.height)
                    val h = w * image.height / image.width
                    val x = index % 4 * 450 + (450 - w) / 2
                    val y = index / 4 * 1000 + (1000 - h) / 2
                    canvas.drawBitmap(image, null, Rect(x,y,x+w,y+h), paint)
                    image.recycle()
                }
            }
            scenario.onActivity {
                it.cacheDir.resolve("contact.png").outputStream().use { out ->
                    sheet.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                sheet.recycle()
            }
        }
    }

    @Test fun renderPracticeAndBossRoundsWithoutAdvancingCollection() {
        val device = InstrumentationRegistry.getInstrumentation()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var model: PlayModel
            scenario.onActivity { model = ViewModelProvider(it)[PlayModel::class.java] }
            runBlocking { withTimeout(5000) { model.loaded.first { it } } }
            val before = model.progress.value
            val best = model.settings.value.best
            val rng = Random(111)
            val rounds = Trick.challenges.map { buildRound(it, 13, true, rng) } +
                Boss.entries.map { buildRound(it.main, 20, true, rng, it) }
            assertEquals(53, rounds.size)
            for (round in rounds) {
                scenario.onActivity { model.practice(round.copy(readyMs = 0)) }
                runBlocking { withTimeout(3000) { model.play.first { it?.phase == Phase.RUNNING } } }
                device.waitForIdleSync()
                SystemClock.sleep(120)
                scenario.onActivity {
                    assertEquals(round.key, model.play.value?.round?.key)
                    model.down(SystemClock.uptimeMillis())
                    assertEquals(Phase.RESULT, model.play.value?.phase)
                }
                device.waitForIdleSync()
                scenario.onActivity { model.home() }
            }
            assertEquals(before, model.progress.value)
            assertEquals(best, model.settings.value.best)
        }
    }
}
