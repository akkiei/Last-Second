package com.akashshukla.lastsecond

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class ProfileStatus { CHECKING, GUEST, CONNECTING, CONNECTED, RETRY }

// Keep Play Games identity separate from local tester slots and scores.
internal class ProfileSession(private val request: (Boolean, (Boolean) -> Unit) -> Unit) {
    var status by mutableStateOf(ProfileStatus.CHECKING)
        private set
    private var generation = 0

    fun check() {
        if (status != ProfileStatus.CONNECTING) start(false)
    }

    fun connect() {
        if (status == ProfileStatus.GUEST || status == ProfileStatus.RETRY) start(true)
    }

    private fun start(interactive: Boolean) {
        val current = ++generation
        status = if (interactive) ProfileStatus.CONNECTING else ProfileStatus.CHECKING
        request(interactive) { success ->
            if (generation == current) {
                status = when {
                    success -> ProfileStatus.CONNECTED
                    interactive -> ProfileStatus.RETRY
                    else -> ProfileStatus.GUEST
                }
            }
        }
    }
}

@Composable
internal fun ProfilePanel(session: ProfileSession) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Google Play Games", fontFamily = barlow, fontSize = 20.sp)
        when (session.status) {
            ProfileStatus.CONNECTED -> Text("Signed in. Progress stays on this device.")
            ProfileStatus.CHECKING -> Text("Checking profile…")
            ProfileStatus.CONNECTING -> Text("Signing in…")
            else -> {
                Text(if (session.status == ProfileStatus.RETRY)
                    "Sign-in didn’t finish. You can keep playing offline."
                else "Use an existing profile or create one. Playing offline is always available.")
                Button(session::connect, Modifier.fillMaxWidth()) {
                    Text(if (session.status == ProfileStatus.RETRY) "Try again" else "Sign in or create profile")
                }
            }
        }
        HorizontalDivider(Modifier.padding(vertical = 6.dp))
    }
}
