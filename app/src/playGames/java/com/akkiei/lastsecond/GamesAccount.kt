package com.akkiei.lastsecond

import android.app.Application
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.*
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.google.android.gms.games.PlayGames
import com.google.android.gms.games.PlayGamesSdk

class GamesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        PlayGamesSdk.initialize(this)
    }
}

@Composable
internal fun rememberGamesProfile(): ProfileSession? {
    val activity = LocalActivity.current ?: return null
    val client = remember(activity) { PlayGames.getGamesSignInClient(activity) }
    val session = remember(client) {
        ProfileSession(loadName = { reply ->
            PlayGames.getPlayersClient(activity).currentPlayer.addOnCompleteListener { player ->
                reply(if (player.isSuccessful) player.result?.displayName else null)
            }
        }) { interactive, finish ->
            val task = if (interactive) client.signIn() else client.isAuthenticated()
            task.addOnCompleteListener { result ->
                finish(result.isSuccessful && result.result.isAuthenticated)
            }
        }
    }
    LifecycleResumeEffect(session) {
        session.check()
        onPauseOrDispose { }
    }
    return session
}
