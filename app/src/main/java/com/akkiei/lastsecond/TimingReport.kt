package com.akkiei.lastsecond

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akkiei.lastsecond.game.Timing

@Composable
internal fun TimingButton(stats: Timing, label: String = "TIMING REPORT") {
    if (stats.rounds == 0) return
    var open by rememberSaveable(stats) { mutableStateOf(false) }
    OutlinedButton({ open = true }, border = BorderStroke(2.dp, ink),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = ink)) {
        ButtonGlyph(R.drawable.ic_stats, 18)
        Text(label, fontFamily = barlow, fontSize = 16.sp)
    }
    if (!open) return
    AlertDialog(onDismissRequest = { open = false }, containerColor = yellow,
        title = { Text("TIMING REPORT", fontFamily = anton, color = ink) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.fillMaxWidth().background(ink, RoundedCornerShape(18.dp)).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stats.rating, fontFamily = anton, fontSize = 26.sp, color = mint)
                    Text("Scored on ${stats.scored} of ${stats.rounds} attempts", color = Color.White)
                }
                listOf("Average error" to precision(stats.average), "Accuracy" to "${stats.accuracy}%",
                    "Tendency" to stats.tendency, "Closest to target" to precision(stats.closestUs),
                    "Missed taps" to stats.misses.toString()).forEach { (name, value) ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(name, color = ink)
                        Text(value, color = ink, fontFamily = barlow, fontSize = 17.sp)
                    }
                }
                HorizontalDivider(color = ink.copy(alpha = .3f))
                Text(when {
                    stats.taps == 0 -> "Try tapping while the last second is still visible."
                    stats.rating == "Human Stopwatch" -> "Every tap was a scoring hit. Keep that rhythm."
                    stats.tendency == "Late" -> "Tap a little sooner. Aim just before the target."
                    stats.tendency == "Early" -> "Wait a little longer before tapping."
                    else -> "Early and late offsets balance to within 20 ms."
                }, fontFamily = barlow, fontSize = 17.sp, color = ink)
                Text("Accuracy is the share of rounds that earned points. Average error measures distance from the target on the game clock. No-tap rounds lower accuracy and are excluded from timing averages.",
                    fontSize = 13.sp, color = ink)
            }
        },
        confirmButton = { Button({ open = false }, colors = ButtonDefaults.buttonColors(containerColor = ink)) {
            Text("Done", color = Color.White)
        } })
}
