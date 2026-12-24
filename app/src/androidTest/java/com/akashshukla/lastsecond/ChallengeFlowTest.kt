package com.akashshukla.lastsecond

import android.os.SystemClock
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.akashshukla.lastsecond.game.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class ChallengeFlowTest {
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
            assertEquals(40, rounds.size)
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
