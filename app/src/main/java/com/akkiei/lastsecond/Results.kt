package com.akkiei.lastsecond

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.akkiei.lastsecond.game.Trick
import com.akkiei.lastsecond.telemetry.RunEvent

@Composable
internal fun Summary(p: Play, start: () -> Unit, home: () -> Unit,
                     offer: ShowReward?, event: (RunEvent) -> Unit, grant: () -> Unit) {
    val scale = LocalScale.current
    val daily = p.dailyDay != null
    val gap = (14 * scale).dp
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val height = maxHeight
        Column(Modifier.widthIn(max = (390 * scale.coerceAtLeast(.85f)).dp).fillMaxWidth()
            .verticalScroll(rememberScrollState()).heightIn(min = height)
            .padding(horizontal = (22 * scale).dp, vertical = gap),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(gap)) {
                Clock(p.record || daily && p.run.lives > 0, Modifier.size((84 * scale).dp).rotate(-10f),
                    lost = !p.record && p.run.lives == 0)
                val title = if (daily) "DAILY SCORE" else "GAME OVER"
                Box(Modifier.rotate(-3f)) {
                    Label(title, 46, Modifier.offset(y = 4.dp).clearAndSetSemantics {}, true, Color(0xffff8c13))
                    Label(title, 46, headline = true)
                }
            }
            ScorePanel(p)
            TimingButton(p.timing)
            SlowReplayAction(p)
            if (!daily) {
                Column(Modifier.fillMaxWidth().padding(vertical = gap),
                    verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Label("★  MASTERY", 18)
                        Label("${p.stars} / ${Trick.maxStars}", 18)
                    }
                    LinearProgressIndicator(progress = { p.stars / Trick.maxStars.toFloat() },
                        modifier = Modifier.fillMaxWidth().height(9.dp),
                        color = ink, trackColor = ink.copy(alpha = .15f), gapSize = 0.dp,
                        drawStopIndicator = {})
                }
                p.insight?.let {
                    Text(it, modifier = Modifier.fillMaxWidth().background(Color.White.copy(alpha=.65f),
                        RoundedCornerShape(14.dp)).padding(12.dp), fontFamily = barlow)
                }
                if (p.discoveries.isNotEmpty()) {
                    Column(Modifier.fillMaxWidth().padding(bottom = gap),
                        verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Label("NEW CHALLENGES", 16)
                        FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            p.discoveries.forEach {
                                Label(it.title, 14, Modifier.background(Color.White.copy(alpha = .6f),
                                    RoundedCornerShape(8.dp)).padding(horizontal = 9.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
                Button(start, Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ink, contentColor = Color.White)) {
                    ButtonGlyph(R.drawable.ic_replay, 28)
                    Label("PLAY AGAIN", 30, headline = true)
                }
            } else Label("NEXT CHALLENGE AT MIDNIGHT", 19)

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically) {
                ShareScore(CardScore(p.day, p.run.score, p.closest, p.round.number, p.perfects, daily,
                    p.continued), withIcon = true)
                VerticalDivider(Modifier.height(20.dp), color = ink.copy(alpha = .35f))
                TextButton(home, colors = ButtonDefaults.textButtonColors(contentColor = ink)) {
                    ButtonGlyph(R.drawable.ic_home, 20)
                    Label("HOME", 17)
                }
            }
            // Reserve the slot so a late ad never moves the replay button under a finger.
            if (p.canContinue && p.round.number > 5 && BuildConfig.ADS_ENABLED) {
                Box(Modifier.height(54.dp), contentAlignment = Alignment.Center) {
                    if (offer != null) {
                        LaunchedEffect(p.serial) { event(RunEvent.OFFER) }
                        OutlinedButton({ offer(event, grant) }, border = BorderStroke(1.5.dp, ink),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ink)) {
                            ButtonGlyph(R.drawable.ic_video, 20)
                            Label("WATCH AD FOR 1 EXTRA LIFE", 16)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScorePanel(p: Play) {
    val scale = LocalScale.current
    Column(Modifier.fillMaxWidth().background(ink, RoundedCornerShape((25 * scale).dp))
        .padding(vertical = (18 * scale).dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (p.record) {
            Label("★  NEW BEST  ★", 17, Modifier.background(mint, RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 4.dp), color = ink)
        } else Label(if (p.continued) "CONTINUED RUN" else "YOUR SCORE", 17, color = yellow)
        Row(verticalAlignment = Alignment.Bottom) {
            Label(p.run.score.toString(), if (p.run.score > 999999) 44 else 76, Modifier.alignByBaseline(), headline = true, color = Color.White)
            Label("PTS", 20, Modifier.alignByBaseline().padding(start = 6.dp), color = yellow)
        }
        p.result?.let { result ->
            val style = result.outcomeStyle()
            val us = result.remainingUs
            val target = p.round.targetMs > 0
            val timing = when {
                us == null -> "NO TAP"
                us == 0L -> "0 ms"
                us < 0 -> "${precision(-us)} late"
                target -> "${precision(us)} before target"
                else -> "${precision(us)} early"
            }
            Column(Modifier.fillMaxWidth(.9f).padding(top = (8 * scale).dp)
                .background(style.background, RoundedCornerShape(14.dp))
                .padding(horizontal = 6.dp, vertical = 7.dp).semantics(mergeDescendants = true) {},
                horizontalAlignment = Alignment.CenterHorizontally) {
                val name = if (p.round.trick == Trick.PLAIN) "COUNTDOWN" else p.round.title
                Label("LAST ROUND  •  $name", 14, color = style.foreground)
                Label("${style.resultTitle(target)}  •  $timing", 17, color = style.foreground)
            }
        }
        HorizontalDivider(Modifier.fillMaxWidth(.9f).padding(vertical = (15 * scale).dp),
            color = Color.White.copy(alpha = .25f))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            listOf("ROUNDS" to p.round.number.toString(), "PERFECTS" to p.perfects.toString(),
                "CLOSEST" to precision(p.closest), "BEST COMBO" to "×${p.combo}").forEach { (label, value) ->
                Column(Modifier.weight(1f).semantics(mergeDescendants = true) {},
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Label(label, 12, color = yellow)
                    Label(value, if (value.length > 6) 16 else 21, headline = true, color = Color.White)
                }
            }
        }
    }
}
