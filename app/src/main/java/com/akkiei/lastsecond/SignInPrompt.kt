package com.akkiei.lastsecond

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val runsBeforePrompt = listOf(3, 7, 15)

internal data class PromptSchedule(val runs: Int = 0, val shown: Int = 0) {
    val due get() = runsBeforePrompt.getOrNull(shown)?.let { runs >= it } ?: false
    fun afterRun() = copy(runs = runs + 1)
    fun afterPrompt() = PromptSchedule(shown = shown + 1)
}

@Composable
internal fun SignInPrompt(due: Boolean, hasLeaderboard: Boolean, onShown: () -> Unit,
                          account: @Composable () -> ProfileSession? = { rememberGamesProfile() }) {
    var open by rememberSaveable { mutableStateOf(false) }
    if (!due && !open) return
    val session = account() ?: return
    LaunchedEffect(session.status, due) {
        if (due && !open && session.status == ProfileStatus.GUEST) {
            open = true
            onShown()
        }
    }
    if (!open) return
    AlertDialog(onDismissRequest = { open = false }, containerColor = yellow,
        title = { Text(if (hasLeaderboard) "JOIN THE LEADERBOARD" else "SIGN IN TO PLAY GAMES", fontFamily = anton) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text((if (hasLeaderboard) "Sign in to put your next Classic scores on the world leaderboard."
                    else "Connect your Google Play Games profile to Last Second.") +
                    " Your progress on this device stays here either way.")
                ProfilePanel(session)
            }
        },
        confirmButton = {
            TextButton({ open = false }) {
                Text(if (session.status == ProfileStatus.CONNECTED) "Done" else "Not now")
            }
        })
}
