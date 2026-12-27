package com.akkiei.lastsecond

import android.content.Intent
import android.net.Uri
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

class DuelFlowTest {
    @Test fun chatLinkCoversAllFiveTaps() {
        val link = Duel(42, taps = listOf(500L, 320L, -1L, 1750L, -1L)).link()
        val message = android.text.SpannableString("Beat my score!\n$link")
        assertTrue(android.text.util.Linkify.addLinks(message, android.text.util.Linkify.WEB_URLS))
        assertEquals(link, message.getSpans(0, message.length, android.text.style.URLSpan::class.java).single().url)
    }

    @Test fun openLinkPlayFiveRoundsAndPassWithoutChangingProgress() {
        val device = InstrumentationRegistry.getInstrumentation()
        val match = Duel(42, taps = listOf(500L, 320L, -1L, 1750L, 880L))
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("lastsecond://duel/v1/42/500,320,-1,1750,880"))
            .addCategory(Intent.CATEGORY_BROWSABLE)
            .setPackage(device.targetContext.packageName).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ActivityScenario.launch<MainActivity>(intent).use { scenario ->
            lateinit var model: PlayModel
            scenario.onActivity { model = ViewModelProvider(it)[PlayModel::class.java] }
            runBlocking { withTimeout(5000) { model.loaded.first { it } } }
            val before = model.progress.value
            val best = model.settings.value.best
            val opponent = checkNotNull(model.duel.value)
            assertEquals(match.taps, opponent.rival)
            scenario.onActivity { model.beginTurn(opponent) }
            repeat(5) { i ->
                assertEquals(match.rounds[i], model.play.value?.round)
                scenario.onActivity { model.acknowledge() }
                runBlocking { withTimeout(5000) { model.play.first { it?.phase == Phase.RUNNING } } }
                device.runOnMainSync { model.down(SystemClock.uptimeMillis()) }
                assertEquals(Phase.RESULT, model.play.value?.phase)
                SystemClock.sleep(480)
                device.runOnMainSync { model.finishTurn() }
            }
            assertNull(model.play.value)
            val finished = checkNotNull(model.duel.value)
            assertTrue(finished.done)
            assertEquals(finished.taps, finished.rematch().rival)
            scenario.onActivity { model.beginTurn(finished.rematch()) }
            scenario.recreate()
            scenario.onActivity { model.leaveTurn() }
            assertEquals(finished, model.duel.value)
            scenario.onActivity {
                model.home()
                model.openDuel()
            }
            assertEquals(finished, model.duel.value)
            scenario.onActivity { model.newDuel() }
            assertTrue(model.duel.value!!.taps.isEmpty())
            assertEquals(before,model.progress.value)
            assertEquals(best,model.settings.value.best)
        }
    }
}
