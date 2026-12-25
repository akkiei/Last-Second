package com.akashshukla.lastsecond

import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfilePanelTest {
    @Test fun guestCanCancelAndRetryWithoutContactingGoogle() {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        fun search(node: AccessibilityNodeInfo?, text: String): AccessibilityNodeInfo? {
            if (node == null || node.text?.toString() == text) return node
            for (i in 0 until node.childCount) {
                search(node.getChild(i), text)?.let { return it }
            }
            return null
        }
        fun find(text: String): AccessibilityNodeInfo {
            val deadline = SystemClock.uptimeMillis() + 4000
            while (SystemClock.uptimeMillis() < deadline) {
                search(automation.rootInActiveWindow, text)?.let { return it }
                SystemClock.sleep(60)
            }
            error("Missing profile text $text")
        }
        fun press(text: String) {
            var node = find(text)
            while (!node.isClickable) node = checkNotNull(node.parent)
            assertTrue(node.performAction(AccessibilityNodeInfo.ACTION_CLICK))
        }
        var opens = 0
        val board = object : ClassicBoard {
            override fun player(reply: (String?) -> Unit) = reply(null)
            override fun submit(points: Long) = error("Viewing rankings must not submit a score")
            override suspend fun open() = ++opens == 2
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
            press("Try again")
            find("Signed in to Google Play Games.")
            press("View rankings")
            find("Couldn’t open rankings. Check your connection and sign-in, then retry.")
            press("View rankings")
            find("WORLD LEADERBOARD")
            assertTrue(opens == 2)
        }
    }
}
