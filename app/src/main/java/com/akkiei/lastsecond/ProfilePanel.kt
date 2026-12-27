package com.akkiei.lastsecond

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class ProfileStatus { CHECKING, GUEST, CONNECTING, CONNECTED, RETRY }

// Keep Play Games identity separate from local tester slots and scores.
internal class ProfileSession(
    private val loadName: ((String?) -> Unit) -> Unit = { it(null) },
    private val request: (Boolean, (Boolean) -> Unit) -> Unit
) {
    var displayName by mutableStateOf<String?>(null)
        private set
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
        displayName = null
        status = if (interactive) ProfileStatus.CONNECTING else ProfileStatus.CHECKING
        request(interactive) { success ->
            if (generation == current) {
                status = when {
                    success -> ProfileStatus.CONNECTED
                    interactive -> ProfileStatus.RETRY
                    else -> ProfileStatus.GUEST
                }
                if (success) loadName { name ->
                    if (generation == current) displayName = name?.trim()?.takeIf { it.isNotEmpty() }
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
            ProfileStatus.CONNECTED -> {
                session.displayName?.let { name ->
                    Text("Welcome, $name!", fontFamily = barlow, fontSize = 22.sp,
                        maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
                Text("Signed in to Google Play Games.")
            }
            ProfileStatus.CHECKING -> Text("Checking profile…")
            ProfileStatus.CONNECTING -> Text("Signing in…")
            else -> {
                Text(if (session.status == ProfileStatus.RETRY)
                    "You’re signed out. You can keep playing offline or try again."
                else "Use an existing profile or create one. Playing offline is always available.")
                Button(session::connect, Modifier.fillMaxWidth()) {
                    Text(if (session.status == ProfileStatus.RETRY) "Try again" else "Sign in or create profile")
                }
            }
        }
        HorizontalDivider(Modifier.padding(vertical = 6.dp))
    }
}
