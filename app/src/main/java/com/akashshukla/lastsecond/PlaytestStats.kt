package com.akashshukla.lastsecond

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akashshukla.lastsecond.telemetry.breakdown

@Composable
fun PlaytestStats(model: PlayModel, settings: Settings, close: () -> Unit) {
    val player = settings.player
    val rows by model.observations.collectAsState()
    val message by model.notice.collectAsState()
    var byRound by rememberSaveable { mutableStateOf(false) }
    var confirm by rememberSaveable { mutableStateOf(false) }
    var exporting by rememberSaveable { mutableIntStateOf(player) }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) {
        if (it != null) model.exportHistory(exporting, it)
    }
    LaunchedEffect(player) {
        model.notice.value = null
        model.loadHistory(player)
    }
    val groups = remember(rows, byRound) { breakdown(rows, byRound) }
    Column(Modifier.fillMaxSize().background(yellow).safeDrawingPadding().padding(horizontal = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("PLAY STATS", Modifier.weight(1f), fontFamily = anton, fontSize = 32.sp, color = ink)
            TextButton(close) { Text("DONE", fontFamily = barlow) }
        }
        LazyColumn(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Log rounds on this phone", Modifier.weight(1f), fontFamily = barlow, fontSize = 19.sp)
                    Switch(settings.logging, onCheckedChange = { model.logging(it) })
                }
                Text("Keeps the latest 10,000 rounds across testers. No automatic uploads. Choose a tester before playing. Scores remain shared.", fontSize = 14.sp)
            }
            item {
                Text("TESTER", fontFamily = barlow)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 1..5) {
                        Button({ model.selectPlayer(i) }, Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (player == i) ink else Color.White,
                                contentColor = if (player == i) Color.White else ink),
                            contentPadding = PaddingValues(0.dp)) { Text("$i", fontFamily = barlow) }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button({
                        exporting = player
                        save.launch("last-second-p$player.csv")
                    }, enabled = rows.isNotEmpty()) { Text("Export CSV") }
                    TextButton({ confirm = true }, enabled = rows.isNotEmpty()) { Text("Clear tester $player") }
                }
                message?.let { Text(it, fontFamily = barlow) }
            }
            if (rows.isEmpty()) item {
                Text(if (settings.logging) "Play a round to see results here." else "Turn logging on to record future rounds.")
            } else {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(!byRound, { byRound = false }, { Text("Challenge") })
                        FilterChip(byRound, { byRound = true }, { Text("Round") })
                    }
                    Text("Losses include late taps and timeouts. Exits are excluded. Treat small samples as preliminary.", fontSize = 14.sp)
                }
                items(groups) { group ->
                    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = Color.White) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(group.label, fontFamily = barlow, fontSize = 20.sp)
                            Text("${group.attempts} attempts   •   ${group.percent(group.losses)} lost   •   ${group.percent(group.precise)} Good+", fontFamily = barlow)
                            Text("Too early ${group.count("EARLY")}   Late ${group.count("LATE")}   Timeout ${group.count("TIMEOUT")}   Exit ${group.count("EXIT")}", fontSize = 14.sp)
                            Text("Perfect ${group.count("PERFECT")}   Amazing ${group.count("AMAZING")}   Good ${group.count("GOOD")}   Safe ${group.count("SAFE")}", fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text("Clear tester $player history?") },
        text = { Text("This permanently removes their local rounds. High scores and exported files stay intact.") },
        confirmButton = { Button({ model.clearHistory(player); confirm = false }) { Text("Clear") } },
        dismissButton = { TextButton({ confirm = false }) { Text("Cancel") } })
}
