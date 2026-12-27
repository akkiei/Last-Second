package com.akkiei.lastsecond

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.akkiei.lastsecond.game.*

@Composable
internal fun DuelScreen(game: Duel, play: (Duel) -> Unit, newDuel: () -> Unit, close: () -> Unit) {
    BackHandler(onBack = close)
    SystemBars(mint)
    val context = LocalContext.current
    val opponent = game.rival.isNotEmpty()
    var code by rememberSaveable { mutableStateOf("") }
    val imported = remember(code) { Duel.parse(code) }
    val score = game.score(game.taps)
    val against = game.score(game.rival)
    val title = when {
        !game.done -> "FRIEND DUEL"
        !opponent -> "YOUR GHOST"
        score > against -> "YOU WIN!"
        score < against -> "GHOST WINS"
        else -> "DRAW!"
    }
    Column(Modifier.fillMaxSize().background(mint).safeDrawingPadding().verticalScroll(rememberScrollState())
        .padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Label("LAST SECOND   /   FIVE ROUNDS", 17, color=ink)
        Label(title, 44, headline=true, color=ink)
        Clock(game.done && score >= against, Modifier.size(110.dp))
        if (game.done) {
            Column(Modifier.fillMaxWidth().background(ink,RoundedCornerShape(24.dp)).padding(18.dp),
                verticalArrangement=Arrangement.spacedBy(9.dp)) {
                Label(if (opponent) "YOU  $score    /    GHOST  $against" else "$score / 500 PTS",24,color=mint)
                game.rounds.forEachIndexed { i,r ->
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                        Label(r.title,16,color=Color.White)
                        val points = game.points(i, game.taps[i])
                        Label(if (opponent) "$points   /   ${game.points(i,game.rival[i])}" else "$points",16,color=yellow)
                    }
                }
            }
            TimingButton(game.timing())
            Button({ play(game.rematch()) },Modifier.fillMaxWidth()) { Label("PASS PHONE  •  BEAT ME",21) }
            OutlinedButton({
                val share = Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, "Beat my $score points in Last Second! Tap to play Friend Duel.\n${game.link()}")
                context.startActivity(Intent.createChooser(share,"Share challenge"))
            },Modifier.fillMaxWidth()) { Label("SHARE CHALLENGE",20,color=ink) }
            Text("The link includes the round seed and your five tap times.",textAlign=TextAlign.Center)
            ShareScore(CardScore(java.time.LocalDate.now().toEpochDay(),score,
                game.taps.mapIndexedNotNull { i,t -> if(t<0) null else game.rounds[i].curve.remainingUs(t).takeIf { it>=0 } }.minOrNull(),
                5,game.taps.indices.count { game.points(it, game.taps[it]) == 100 },false,duel=true))
            TextButton(newDuel) { Label("NEW DUEL",17,color=ink) }
        } else {
            Text("Same five rounds for both players. Up to 100 points each. No lives, combos or ranked scores.",
                textAlign=TextAlign.Center, fontFamily=barlow, fontSize=20.sp)
            val target = imported ?: game
            if (target.rival.isNotEmpty()) Label("GHOST TO BEAT   ${target.score(target.rival)}",23,color=ink)
            Button({ play(target) },Modifier.fillMaxWidth(),enabled=code.isBlank() || imported != null) {
                Label(if(target.rival.isEmpty()) "PLAY FIRST" else "RACE THE GHOST",24)
            }
            OutlinedTextField(code,{ code=it.take(512) },label={ Text("Paste a link or challenge code") },
                isError=code.isNotBlank() && imported == null, modifier=Modifier.fillMaxWidth(),maxLines=3)
            if (code.isNotBlank() && imported == null)
                Text("That challenge is invalid. Copy the full link or code and try again.", textAlign = TextAlign.Center)
            else if (target.rival.isEmpty())
                Text("Play first, then pass your phone or share a link.",textAlign=TextAlign.Center)
        }
        TextButton(close) { Label("BACK TO ARCADE MODES",17,color=ink) }
    }
}
