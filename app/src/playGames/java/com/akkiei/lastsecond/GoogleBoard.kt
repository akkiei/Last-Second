package com.akkiei.lastsecond

import android.content.ActivityNotFoundException
import android.content.Intent
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.games.PlayGames
import com.google.android.gms.games.leaderboard.LeaderboardVariant

@Composable
internal fun rememberClassicBoard(): ClassicBoard? {
    val id = BuildConfig.CLASSIC_BOARD_ID
    if (id.isBlank()) return null
    val activity = LocalActivity.current ?: return null
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {}
    return remember(activity, lifecycle, launcher) {
        val players = PlayGames.getPlayersClient(activity)
        val rankings = PlayGames.getLeaderboardsClient(activity)
        object : ClassicBoard {
            override fun player(reply: (String?) -> Unit) {
                players.currentPlayerId.addOnCompleteListener { task ->
                    reply(if (task.isSuccessful) task.result else null)
                }
            }

            override fun submit(points: Long) {
                rankings.submitScore(id, points)
            }

            override suspend fun open(weekly: Boolean): Boolean {
                val intent = suspendCancellableCoroutine<Intent?> { continuation ->
                    rankings.getLeaderboardIntent(id, if (weekly) LeaderboardVariant.TIME_SPAN_WEEKLY else LeaderboardVariant.TIME_SPAN_ALL_TIME,
                        LeaderboardVariant.COLLECTION_PUBLIC).addOnCompleteListener { task ->
                        continuation.resume(if (task.isSuccessful) task.result else null)
                    }
                } ?: return false
                if (lifecycle.currentState != Lifecycle.State.RESUMED) return false
                return try {
                    launcher.launch(intent)
                    true
                } catch (_: ActivityNotFoundException) {
                    false
                }
            }
        }
    }
}
