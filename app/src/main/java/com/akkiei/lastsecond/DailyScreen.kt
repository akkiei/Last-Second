package com.akkiei.lastsecond

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.akkiei.lastsecond.game.*
import java.time.LocalDate

typealias ShowReward = ((com.akkiei.lastsecond.telemetry.RunEvent) -> Unit, () -> Unit) -> Unit

data class RewardActions(val offer: ShowReward? = null, val privacy: (() -> Unit)? = null,
                       val showing: Boolean = false)

@Composable
fun DailyDialog(today: Long, saved: DailyProgress?, start: () -> Unit, close: () -> Unit) {
    val progress = saved?.takeIf { it.day == today }
    val finished = progress?.finished == true
    val blocked = saved != null && saved.day > today
    AlertDialog(onDismissRequest = close, containerColor = mint, title = {
        Label("DAILY CHALLENGE",30,headline=true)
    }, text = {
        Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text(LocalDate.ofEpochDay(today).toString(), fontWeight=FontWeight.Bold)
            if (blocked) Text("A later date is already saved. Check your device date.")
            else if (progress != null && finished) {
                Label("${progress.run.score} PTS",34,headline=true)
                Text("${progress.completed}/10 rounds  •  ${progress.perfects} Perfects\nClosest stop  ${precision(progress.closestUs)}")
                Text("A new challenge opens at local midnight.")
                TimingButton(progress.timing)
                ShareScore(CardScore(today,progress.run.score,progress.closestUs,progress.completed,progress.perfects,true))
            } else {
                Text("10 rounds. 3 lives. One attempt today. Everyone gets the same sequence, with three hard rounds at the end.")
                Text("Each result is saved. Resume an unfinished run today. No extra lives or mastery stars.")
                if (progress != null) Text("Round ${progress.completed + 1}   •   ${progress.run.lives} lives left")
            }
        }
    }, confirmButton = {
        if (!finished && !blocked) Button(start) { Text(if (progress == null) "Start daily" else "Resume daily") }
    }, dismissButton = { TextButton(close) { Text("Close") } })
}
