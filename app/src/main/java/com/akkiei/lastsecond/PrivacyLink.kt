package com.akkiei.lastsecond

import android.util.Log
import android.widget.Toast
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler

internal const val PRIVACY_URL = "https://akkiei.github.io/Last-Second/privacy.html"

@Composable
internal fun PrivacyLink() {
    val links = LocalUriHandler.current
    val context = LocalContext.current
    TextButton({
        try {
            links.openUri(PRIVACY_URL)
        } catch (e: IllegalArgumentException) {
            Log.w("PrivacyLink", "No app can open the privacy policy", e)
            Toast.makeText(context, "Couldn’t open a browser. Visit $PRIVACY_URL", Toast.LENGTH_LONG).show()
        }
    }) { Text("Privacy policy") }
}
