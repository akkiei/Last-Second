package com.akkiei.lastsecond

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.akkiei.lastsecond.game.Phase

internal interface ClassicBoard {
    fun player(reply: (String?) -> Unit)
    fun submit(points: Long)
    suspend fun open(weekly: Boolean = false): Boolean
}

// Keep only the run owner's ID in memory. Never upload the device-wide high score.
internal class RankedRun(board: ClassicBoard) {
    private var owner: String? = null
    init { board.player { owner = it } }

    fun finish(board: ClassicBoard, play: Play) {
        val original = owner ?: return
        owner = null
        if (play.phase != Phase.GAME_OVER || play.dailyDay != null ||
            play.round.practice || play.continued || play.run.score < 0) return
        board.player { current ->
            if (current == original) board.submit(play.run.score.toLong())
        }
    }
}

@Composable
internal fun LeaderboardButton(board: ClassicBoard, account: @Composable () -> ProfileSession? = { rememberGamesProfile() }) {
    var dialog by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }

    OutlinedButton({
        failed = false
        dialog = true
    }, Modifier.fillMaxWidth(.78f), border = BorderStroke(2.dp, ink)) {
        ButtonGlyph(R.drawable.ic_leaderboard)
        Label("WORLD LEADERBOARD", 19, color = ink)
    }
    if (dialog) {
        val scope = rememberCoroutineScope()
        var weekly by remember { mutableStateOf(false) }
        var opening by remember { mutableStateOf(false) }
        AlertDialog(onDismissRequest = { dialog = false }, containerColor = yellow,
            title = { Text("CLASSIC RANKINGS", fontFamily = anton) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Your top completed Classic score competes worldwide. Only public Play Games profiles appear.")
                    val session = account()
                    if (session != null) ProfilePanel(session)
                    if (session?.status == ProfileStatus.CONNECTED) {
                        Toggle("This week only", weekly) { weekly = it }
                        Button(enabled = !opening, onClick = {
                            opening = true
                            failed = false
                            scope.launch {
                                val success = board.open(weekly)
                                opening = false
                                failed = !success
                                if (success) dialog = false
                            }
                        }) { Text(if (opening) "Opening…" else "View rankings") }
                    }
                    if (failed) Text("Couldn’t open rankings. Check your connection and sign-in, then retry.")
                }
            },
            confirmButton = { TextButton({ dialog = false }) { Text("Close") } })
    }
}
