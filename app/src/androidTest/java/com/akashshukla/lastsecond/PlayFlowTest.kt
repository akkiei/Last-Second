package com.akashshukla.lastsecond

import android.os.SystemClock
import android.view.MotionEvent
import androidx.test.platform.app.InstrumentationRegistry
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.akashshukla.lastsecond.game.Phase
import com.akashshukla.lastsecond.game.Rating
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlayFlowTest {
    private fun PlayModel.awaitPhase(phase: Phase): Play = runBlocking {
        withTimeout(9000) { checkNotNull(play.first { it?.phase == phase }) }
    }

    private fun withRun(test: (ActivityScenario<MainActivity>, PlayModel, MainActivity) -> Unit) {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var activity: MainActivity
            lateinit var game: PlayModel
            scenario.onActivity {
                activity = it
                game = ViewModelProvider(it)[PlayModel::class.java]
                game.start()
            }
            // An animating countdown can keep the UI busy until the timeout.
            game.awaitPhase(Phase.RUNNING)
            test(scenario, game, activity)
        }
    }

    @Test fun touchDeliveryDelayDoesNotChangeStopTime() = withRun { _, game, activity ->
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        // Replay the original finger-down time through the actual Compose input handler.
        SystemClock.sleep(300)
        var down = 0L
        var visible = 0L
        instrumentation.runOnMainSync {
            assertEquals(Phase.RUNNING, game.play.value?.phase)
            down = SystemClock.uptimeMillis()
            visible = game.time.longValue
        }
        SystemClock.sleep(450)
        instrumentation.runOnMainSync {
            for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
                val event = MotionEvent.obtain(down, down, action, 150f, 300f, 0)
                try { activity.dispatchTouchEvent(event) } finally { event.recycle() }
            }
        }
        val stopped = checkNotNull(game.awaitPhase(Phase.RESULT).result?.remainingUs)
        assertTrue("Visible $visible, stopped $stopped", kotlin.math.abs(visible - stopped) < 200_000)
    }

    @Test fun recreationRestartsSameRoundAndTimeoutWaitsForNext() = withRun { scenario, game, _ ->
        val initial = game.play.value!!
        scenario.moveToState(Lifecycle.State.CREATED)
        SystemClock.sleep(5500)
        scenario.moveToState(Lifecycle.State.RESUMED)
        scenario.recreate()
        val resumed = game.awaitPhase(Phase.RUNNING)
        assertEquals(initial, resumed)
        val missed = game.awaitPhase(Phase.RESULT)
        assertEquals(2, missed.run.lives)
        assertEquals(Rating.LATE, missed.result?.rating)
        assertNull(missed.result?.remainingUs)
        SystemClock.sleep(1400)
        assertEquals(missed, game.play.value)
        scenario.onActivity { game.next() }
        val next = checkNotNull(game.play.value)
        assertEquals(2, next.round.number)
        if (next.round.introduction) {
            SystemClock.sleep(1700)
            assertEquals(Phase.INTRO, game.play.value?.phase)
            scenario.onActivity { game.acknowledge() }
        }
        assertEquals(2, game.awaitPhase(Phase.RUNNING).round.number)
    }
}
