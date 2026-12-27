package com.akkiei.lastsecond

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun PersonalRecords(settings: Settings, close: () -> Unit) {
    Column(Modifier.fillMaxSize().background(yellow).safeDrawingPadding().padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("MY RECORDS", Modifier.weight(1f).semantics { heading() }, fontFamily = anton,
                fontSize = 32.sp, color = ink)
            TextButton(close) { Text("DONE", fontFamily = barlow, color = ink) }
        }
        Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth().background(ink, RoundedCornerShape(24.dp)).padding(vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Record("ALL-TIME BEST", settings.best.toString())
                VerticalDivider(Modifier.height(52.dp), color = Color.White.copy(alpha = .25f))
                Record("CLOSEST", precision(settings.closest))
            }
            Text("Best is the highest Classic score you reached, even if you left the run early.",
                fontFamily = barlow, fontSize = 16.sp, color = ink)
            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_challenges), null, Modifier.size(26.dp), tint = ink)
                Text("CLASSIC TOP 10", Modifier.padding(start = 8.dp).semantics { heading() },
                    fontFamily = anton, fontSize = 24.sp, color = ink)
            }
            Text("Only completed Classic runs on this device appear here.", fontFamily = barlow, fontSize = 16.sp, color = ink)
            var weekly by rememberSaveable { mutableStateOf(false) }
            Toggle("This week only", weekly) { weekly = it }
            val week = monday(java.time.LocalDate.now().toEpochDay())
            val rows = if (!weekly) settings.topRuns else settings.weeklyRuns.takeIf { settings.week == week }.orEmpty()
            if (rows.isEmpty()) {
                Column(Modifier.fillMaxWidth().padding(top = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Clock(true, Modifier.size(118.dp))
                    Text("Finish a Classic run to get on the board.", fontFamily = barlow, color = ink,
                        modifier = Modifier.padding(top = 12.dp))
                }
            }
            rows.forEachIndexed { index, run ->
                Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}
                    .background(if (index == 0) mint else Color.White, RoundedCornerShape(16.dp))
                    .padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.size(34.dp).background(ink, CircleShape), contentAlignment = Alignment.Center) {
                        Text((index + 1).toString(), fontFamily = barlow, color = Color.White)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("${run.score} PTS", fontFamily = anton, fontSize = 22.sp, color = ink)
                        Text("Rounds ${run.rounds}   •   Perfects ${run.perfects}", fontFamily = barlow, color = ink)
                    }
                    if (run.continued) Text("+1 LIFE", fontFamily = barlow, fontSize = 13.sp, color = ink)
                }
            }
        }
    }
}

@Composable
private fun RowScope.Record(label: String, value: String) {
    Column(Modifier.weight(1f).semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontFamily = barlow, fontSize = 16.sp, color = yellow)
        Text(value, fontFamily = anton, fontSize = if (value.length > 7) 23.sp else 31.sp, color = Color.White)
    }
}
