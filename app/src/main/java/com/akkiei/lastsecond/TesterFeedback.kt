package com.akkiei.lastsecond

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.akkiei.lastsecond.game.Boss
import com.akkiei.lastsecond.game.Trick

internal data class TesterFeedback(
    val challenge: String = "",
    val difficulty: String = "",
    val rankings: String = "",
    val extraLife: String = ""
) {
    fun message(version: String): String? {
        if (difficulty.isBlank() && rankings.isBlank() && extraLife.isBlank()) return null
        return buildList {
            add("Last Second $version")
            if (difficulty.isNotBlank()) add("${challenge.ifBlank { "Overall" }} — $difficulty")
            if (rankings.isNotBlank()) add("World rankings — $rankings")
            if (extraLife.isNotBlank()) add("Optional ad for one life — $extraLife")
        }.joinToString("\n")
    }
}

@Composable
private fun FeedbackChoice(question: String, choices: List<String>, selection: String, select: (String) -> Unit) {
    Text(question, fontFamily = barlow)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (choice in choices) {
            FilterChip(selection == choice, { select(if (selection == choice) "" else choice) },
                label = { Text(choice) })
        }
    }
}

@Composable
internal fun TesterFeedbackDialog(close: () -> Unit) {
    val context = LocalContext.current
    var challenge by rememberSaveable { mutableStateOf("") }
    var difficulty by rememberSaveable { mutableStateOf("") }
    var rankings by rememberSaveable { mutableStateOf("") }
    var extraLife by rememberSaveable { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var preview by rememberSaveable { mutableStateOf(false) }
    val message = TesterFeedback(challenge, difficulty, rankings, extraLife).message(BuildConfig.VERSION_NAME)
    AlertDialog(onDismissRequest = close, containerColor = yellow,
        title = { Text(if (preview) "YOUR FEEDBACK" else "PLAYTEST FEEDBACK", fontFamily = anton) },
        text = {
            if (preview && message != null) {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(message, fontFamily = barlow)
                    Text("Only the text above will be shared. Choose your tester group or the developer in the next step.")
                }
            } else {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text("Answer any question. Review before sharing.")
                    Box {
                        OutlinedButton({ expanded = true }, Modifier.fillMaxWidth()) {
                            Text(challenge.ifBlank { "Overall" } + "  ▾")
                        }
                        DropdownMenu(expanded, { expanded = false }, Modifier.heightIn(max = 300.dp)) {
                            val topics = listOf("Overall") + Trick.entries.map { it.title } + Boss.entries.map { it.title }
                            topics.forEach { topic ->
                                DropdownMenuItem({ Text(topic) }, onClick = {
                                    challenge = topic
                                    expanded = false
                                })
                            }
                        }
                    }
                    FeedbackChoice("How did it feel?", listOf("Too easy", "Just right", "Too hard", "Unclear", "Repetitive"),
                        difficulty) { difficulty = it }
                    FeedbackChoice("Would you use world rankings?", listOf("Yes", "Only without sign-in", "No"),
                        rankings) { rankings = it }
                    if (BuildConfig.ADS_ENABLED) FeedbackChoice("Watch an ad for one extra life?",
                        listOf("Worth it", "Would skip", "No offer seen"), extraLife) { extraLife = it }
                }
            }
        },
        confirmButton = {
            Button(enabled = message != null, onClick = {
                if (!preview) preview = true
                else if (message != null) {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, message)
                    }
                    try {
                        context.startActivity(Intent.createChooser(send, "Share feedback"))
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(context, "No app available to share feedback", Toast.LENGTH_SHORT).show()
                    }
                }
            }) { Text(if (preview) "Share" else "Review") }
        },
        dismissButton = {
            TextButton({ if (preview) preview = false else close() }) { Text(if (preview) "Edit" else "Cancel") }
        })
}
