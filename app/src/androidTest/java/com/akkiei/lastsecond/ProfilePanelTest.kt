package com.akkiei.lastsecond

import android.os.SystemClock
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.core.view.drawToBitmap
import android.graphics.Bitmap
import com.akkiei.lastsecond.game.*
import com.akkiei.lastsecond.game.Result
import com.akkiei.lastsecond.telemetry.RunEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfilePanelTest {
    private val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
    private fun search(node: AccessibilityNodeInfo?, text: String): AccessibilityNodeInfo? {
        if (node == null || node.text?.toString() == text || node.contentDescription?.toString() == text) return node
        for (i in 0 until node.childCount) {
            search(node.getChild(i), text)?.let { return it }
        }
        return null
    }
    private fun find(text: String): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + 4000
        while (SystemClock.uptimeMillis() < deadline) {
            search(automation.rootInActiveWindow, text)?.let { return it }
            SystemClock.sleep(60)
        }
        error("Missing profile text $text")
    }
    private fun press(text: String) {
        // A selection may enable the next action one composition after its label appears.
        val deadline = SystemClock.uptimeMillis() + 4000
        do {
            var node: AccessibilityNodeInfo? = find(text)
            while (node != null && !node.isClickable) node = node.parent
            if (node != null && node.isEnabled && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
            SystemClock.sleep(60)
        } while (SystemClock.uptimeMillis() < deadline)
        error("Could not press $text")
    }

    @Test fun arcadeHandoffAndBothHorrorReportsLeaveClassicAlone() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var model: PlayModel
            scenario.onActivity { model = ViewModelProvider(it)[PlayModel::class.java] }
            find("PLAY")
            val before = model.progress.value
            val best = model.settings.value.best
            val today = model.daily.value
            fun miss() {
                runBlocking { withTimeout(5000) { model.play.first { it?.phase == Phase.RUNNING } } }
                scenario.onActivity { model.down(SystemClock.uptimeMillis()) }
                find("TOO EARLY")
                SystemClock.sleep(500)
            }
            press("ARCADE MODES")
            press("FRIEND DUEL")
            find("PLAY FIRST")
            press("BACK TO ARCADE MODES")
            press("PASS THE BOMB")
            press("3")
            find("3 STILL IN")
            press("I’M READY")
            miss()
            press("PASS PHONE")
            find("HAND TO PLAYER 2")
            scenario.recreate()
            press("I’M READY")
            miss()
            press("SEE RESULTS")
            find("PLAYER 3 WINS!")
            press("TIMING REPORT")
            find("Accuracy")
            find("0%")
            press("Done")
            press("ALL MODES")
            for (mode in listOf("HAUNTED CLOCK", "THE WATCHER")) {
                press(mode)
                press("START")
                miss()
                press("NEXT ROUND")
                miss()
                press("SEE RESULTS")
                find("CAUGHT!")
                press("TIMING REPORT")
                find("Scored on 0 of 2 attempts")
                find("Early")
                press("Done")
                press("ALL MODES")
            }
            press("HOME")
            find("PLAY")
            assertEquals(before, model.progress.value)
            assertEquals(best, model.settings.value.best)
            assertEquals(today, model.daily.value)
        }
    }

    @Test fun musicToggleIsIndependentAndSurvivesRelaunch() {
        fun openSettings(scenario: ActivityScenario<MainActivity>): PlayModel {
            lateinit var model: PlayModel
            scenario.onActivity { model = ViewModelProvider(it)[PlayModel::class.java] }
            press("Settings")
            find("Music")
            find("Sound effects")
            return model
        }
        fun awaitMusic(model: PlayModel, enabled: Boolean) = runBlocking {
            withTimeout(4000) { model.settings.first { it.music == enabled } }
        }
        val original = ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val model = openSettings(scenario)
            val initial = model.settings.value
            press("Music")
            assertEquals(initial.audio, awaitMusic(model, !initial.music).audio)
            initial
        }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val model = openSettings(scenario)
            assertEquals(!original.music, model.settings.value.music)
            press("Music")
            assertEquals(original.audio, awaitMusic(model, original.music).audio)
            press("Done")
        }
    }

    @Test fun trophyOpensPersonalRecordsSeparatelyFromStats() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var game: PlayModel
            scenario.onActivity { game = ViewModelProvider(it)[PlayModel::class.java] }
            find("PLAY")
            assertTrue(search(automation.rootInActiveWindow, "VIEW STATS") == null)
            val records = game.settings.value
            press("BEST  ${records.best}")
            find("MY RECORDS")
            find("ALL-TIME BEST")
            find("Best is the highest Classic score you reached, even if you left the run early.")
            find("CLASSIC TOP 10")
            find("Only completed Classic runs on this device appear here.")
            find("CLOSEST")
            find(precision(records.closest))
            find(records.best.toString())
            assertTrue(search(automation.rootInActiveWindow, "PLAY STATS") == null)
            scenario.recreate()
            find("MY RECORDS")
            press("DONE")
            press("Settings")
            press("Playtest stats")
            find("PLAY STATS")
            assertTrue(search(automation.rootInActiveWindow, "CLASSIC TOP 10") == null)
            press("DONE")
            find("PLAY")
        }
    }

    @Test fun resultsAlwaysWaitAcrossRecreationWithoutASetting() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var game: PlayModel
            scenario.onActivity { game = ViewModelProvider(it)[PlayModel::class.java] }
            press("Settings")
            find("Reduce motion")
            assertTrue(search(automation.rootInActiveWindow, "Wait for next round") == null)
            press("Done")
            scenario.onActivity { game.start() }
            runBlocking { withTimeout(5000) { game.play.first { it?.phase == Phase.RUNNING } } }
            scenario.onActivity { game.down(SystemClock.uptimeMillis()) }
            find("NEXT ROUND")
            scenario.recreate()
            SystemClock.sleep(1600)
            assertEquals(Phase.RESULT, game.play.value?.phase)
            press("NEXT ROUND")
            runBlocking { withTimeout(3000) { game.play.first { it?.round?.number == 2 } } }
        }
    }

    @Test fun rendersClassicRecordAndDailyResults() {
        val classic = Play(Round(22, Trick.PLAIN, TimeCurve(5000)), Phase.GAME_OVER,
            Run(score = 270, lives = 0), Result(null, Rating.LATE, 0), 0, 0, 85000, true,
            discoveries = listOf(Trick.BLACKOUT, Trick.SPEED_SHIFT, Trick.FAKEOUT, Trick.SHRINK, Trick.SHELL_GAME),
            stars = 3, canContinue = true)
        val daily = classic.copy(dailyDay = 21000L, round = classic.round.copy(number = 10, trick = Trick.FUSE),
            run = Run(score = 270, lives = 2), perfects = 1, combo = 1,
            record = false, canContinue = false, discoveries = emptyList(), closest = 28000L,
            result = Result(28000L, Rating.PERFECT, 100), stoppedAt = 4972L,
            timing = Timing().add(Result(28000L, Rating.PERFECT, 100)))
        val current = mutableStateOf(classic)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity {
                it.setContent {
                    MaterialTheme {
                        BoxWithConstraints(Modifier.fillMaxSize().background(yellow).safeDrawingPadding()) {
                            val k = minOf(maxWidth.value / 390, maxHeight.value / 800, 1.6f)
                            CompositionLocalProvider(LocalScale provides k, androidx.compose.material3.LocalContentColor provides ink) {
                                Summary(current.value, {}, {}, { _, _ -> }, {}, {})
                            }
                        }
                    }
                }
            }
            fun capture(name: String) {
                InstrumentationRegistry.getInstrumentation().waitForIdleSync()
                scenario.onActivity {
                    val image = it.window.decorView.drawToBitmap()
                    it.cacheDir.resolve("$name.png").outputStream().use { out ->
                        image.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    image.recycle()
                }
            }
            find("PLAY AGAIN")
            find("SHELL GAME")
            find("270")
            find("LAST ROUND  •  COUNTDOWN")
            find("TIME’S UP!  •  NO TAP")
            assertTrue(search(automation.rootInActiveWindow, "Slow replay at quarter speed") == null)
            capture("classic")
            scenario.onActivity { current.value = daily }
            find("NEXT CHALLENGE AT MIDNIGHT")
            find("HOME")
            assertTrue(search(automation.rootInActiveWindow, "PLAY AGAIN") == null)
            find("LAST ROUND  •  FUSE")
            find("PERFECT!  •  28 ms early")
            capture("daily")
            press("TIMING REPORT")
            find("Human Stopwatch")
            find("100%")
            press("Done")
            press("Slow replay at quarter speed")
            find("YOUR TAP  •  ¼×")
            press("Done")
            find("DAILY SCORE")
            scenario.onActivity {
                current.value = classic.copy(result = Result(-11000L, Rating.LATE, 0),
                    stoppedAt = 5011L, discoveries = emptyList())
            }
            find("SO CLOSE!  •  11 ms late")
            press("Slow replay at quarter speed")
            find("TAP")
            press("Replay")
            val deadline = SystemClock.uptimeMillis() + 1500
            while (search(automation.rootInActiveWindow, "TAP") != null && SystemClock.uptimeMillis() < deadline) {
                SystemClock.sleep(40)
            }
            assertTrue(search(automation.rootInActiveWindow, "TAP") == null)
            find("TAP")
            press("Done")
            find("PLAY AGAIN")
        }
    }

    @Test fun gameOverKeepsReplayAvailableWhenAnOfferFailsOrIsMissing() {
        org.junit.Assume.assumeTrue(BuildConfig.ADS_ENABLED)
        val play = Play(Round(6, Trick.PLAIN, TimeCurve(5000)), Phase.GAME_OVER,
            Run(score = 230, lives = 0), null, 1, 1, 14000, false, canContinue = true)
        val events = mutableListOf<RunEvent>()
        val offer = mutableStateOf<ShowReward?>(null)
        var replays = 0
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity {
                it.setContent {
                    MaterialTheme {
                        Summary(play, { replays++ }, {}, offer.value, { events.add(it) }) {
                            error("Failed ad granted a life")
                        }
                    }
                }
            }
            press("PLAY AGAIN")
            scenario.onActivity {
                assertTrue(events.isEmpty())
                offer.value = { event, grant ->
                    offer.value = null
                    event(RunEvent.OPT_IN)
                    event(RunEvent.SHOW_FAILED)
                    ContinueGate(grant).apply { fail(); dismiss(); reward() }
                }
            }
            press("WATCH AD FOR 1 EXTRA LIFE")
            press("PLAY AGAIN")
            scenario.onActivity {
                assertEquals(2, replays)
                assertEquals(listOf(RunEvent.OFFER, RunEvent.OPT_IN, RunEvent.SHOW_FAILED), events)
            }
        }
    }

    @Test fun feedbackPreviewCanBeEditedAndCancelled() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val closed = mutableStateOf(false)
            scenario.onActivity {
                it.setContent {
                    MaterialTheme {
                        if (closed.value) Text("Feedback closed") else TesterFeedbackDialog { closed.value = true }
                    }
                }
            }
            press("Unclear")
            press("Review")
            find("Last Second ${BuildConfig.VERSION_NAME}\nOverall — Unclear")
            press("Edit")
            press("Just right")
            press("Review")
            find("Last Second ${BuildConfig.VERSION_NAME}\nOverall — Just right")
            press("Edit")
            press("Cancel")
            find("Feedback closed")
        }
    }

    @Test fun guestCanCancelAndRetryWithoutContactingGoogle() {
        var opens = 0
        val board = object : ClassicBoard {
            override fun player(reply: (String?) -> Unit) = reply(null)
            override fun submit(points: Long) = error("Viewing rankings must not submit a score")
            override suspend fun open(weekly: Boolean): Boolean {
                assertEquals(opens == 1, weekly)
                return ++opens == 2
            }
        }
        var attempts = 0
        val session = ProfileSession { interactive, finish -> finish(interactive && ++attempts == 2) }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity {
                session.check()
                it.setContent {
                    MaterialTheme {
                        LeaderboardButton(board) { session }
                    }
                }
            }
            press("WORLD LEADERBOARD")
            press("Sign in or create profile")
            find("You’re signed out. You can keep playing offline or try again.")
            press("Try again")
            find("Signed in to Google Play Games.")
            press("View rankings")
            find("Couldn’t open rankings. Check your connection and sign-in, then retry.")
            press("This week only")
            press("View rankings")
            find("WORLD LEADERBOARD")
            assertTrue(opens == 2)
        }
    }

    @Test fun signInPromptWaitsForGuestAndShowsOnce() {
        var reply: ((Boolean) -> Unit)? = null
        val session = ProfileSession(loadName = { it("Nova") }) { interactive, finish ->
            if (interactive) finish(true) else reply = finish
        }
        val due = mutableStateOf(true)
        var shown = 0
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity {
                session.check()
                it.setContent {
                    MaterialTheme {
                        Text("Home")
                        SignInPrompt(due.value, false, { shown++; due.value = false }) { session }
                    }
                }
            }
            find("Home")
            assertEquals(0, shown)
            scenario.onActivity { checkNotNull(reply)(false) }
            find("SIGN IN TO PLAY GAMES")
            press("Sign in or create profile")
            find("Signed in to Google Play Games.")
            find("Welcome, Nova!")
            press("Done")
            find("Home")
            assertEquals(1, shown)
        }
    }

    @Test fun signedInPlayerIsNotPrompted() {
        val session = ProfileSession { _, finish -> finish(true) }
        var shown = 0
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity {
                session.check()
                it.setContent {
                    MaterialTheme {
                        Text("Home")
                        SignInPrompt(true, true, { shown++ }) { session }
                    }
                }
            }
            find("Home")
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            assertEquals(0, shown)
        }
    }
}
