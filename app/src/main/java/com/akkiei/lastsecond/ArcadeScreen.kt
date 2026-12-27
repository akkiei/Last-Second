package com.akkiei.lastsecond

import android.animation.ValueAnimator
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.akkiei.lastsecond.game.*

internal val Mode.surface get() = when (this) {
    Mode.BOMB -> Color(0xffff9257)
    Mode.HAUNTED -> Color(0xff302052)
    Mode.WATCHER -> Color(0xff160f20)
}
private val Mode.accent get() = when (this) {
    Mode.BOMB -> yellow
    Mode.HAUNTED -> Color(0xffacffda)
    Mode.WATCHER -> Color(0xffff768c)
}

@Composable
internal fun ArcadeLobby(game: Arcade?, settings: Settings, select: (Arcade?) -> Unit,
                         play: () -> Unit, openDuel: () -> Unit, home: () -> Unit) {
    var count by rememberSaveable { mutableIntStateOf(2) }
    val mode = game?.mode
    val bg = mode?.surface ?: yellow
    val fg = if (mode == null || mode == Mode.BOMB) ink else Color.White
    fun back() { if (game == null) home() else select(null) }
    BackHandler { back() }
    SystemBars(bg)
    CompositionLocalProvider(LocalContentColor provides fg) {
        Column(Modifier.fillMaxSize().background(bg).safeDrawingPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 23.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Label(if (game == null) "LAST SECOND" else "LAST SECOND   /   OFFLINE", 16)
            Label(mode?.title ?: "ARCADE MODES", 38, headline = true)
            if (game == null) {
                ModeCard("FRIEND DUEL", "2 players • Pass the phone or share a link", mint, ink, openDuel) {
                    DuelEmblem(it)
                }
                for (option in Mode.entries) {
                    ModeCard(option.title, option.description, option.surface,
                        if (option == Mode.BOMB) ink else Color.White,
                        { select(Arcade(option, List(if (option == Mode.BOMB) count else 1) { Seat() })) }) {
                        Emblem(option, it)
                    }
                }
                Text("Play for fun. Classic scores and mastery stay separate.", textAlign = TextAlign.Center)
            } else {
                Emblem(game.mode, Modifier.size(if (game.done) 100.dp else 140.dp))
                if (game.done) {
                    Label(when {
                        game.bomb -> "PLAYER ${game.current + 1} WINS!"
                        game.lives > 0 -> "YOU ESCAPED!"
                        else -> "CAUGHT!"
                    }, 32, headline = true)
                    game.players.forEachIndexed { index, seat ->
                        Column(Modifier.fillMaxWidth().background(ink, RoundedCornerShape(18.dp))
                            .border(1.dp, game.mode.accent.copy(alpha = .5f), RoundedCornerShape(18.dp)).padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            val who = if (game.bomb) "PLAYER ${index+1}" else "${seat.timing.rounds} ROUNDS"
                            Label("$who   •   ${seat.points} PTS", 22, color = game.mode.accent)
                            if (seat.timing.rounds == 0) Label("NO TURN NEEDED", 16, color = Color.White)
                            else TimingButton(seat.timing)
                        }
                    }
                    Button({ select(Arcade(game.mode, List(game.players.size) { Seat() })) },
                        Modifier.fillMaxWidth().heightIn(min = 56.dp), border = BorderStroke(2.dp, ink),
                        colors = ButtonDefaults.buttonColors(containerColor = game.mode.accent, contentColor = ink)) {
                        ButtonGlyph(R.drawable.ic_replay, 25)
                        Label("PLAY AGAIN", 27, headline = true)
                    }
                } else {
                    if (game.bomb) {
                        if (game.turn == 1) {
                            Label("PLAYERS", 18)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (n in 2..6) {
                                    FilterChip(selected = game.players.size == n, onClick = {
                                        count = n
                                        select(Arcade(Mode.BOMB, List(n) { Seat() }))
                                    }, label = { Text("$n", fontFamily = barlow, fontSize = 18.sp) })
                                }
                            }
                        }
                        if (game.turn > 1) Label("TURN ${game.turn}  •  ${game.player.points} PTS", 19)
                        Label("HAND TO PLAYER ${game.current+1}", 29, headline = true)
                        Label("${game.players.count { !it.out }} STILL IN", 17)
                    }
                    val rules = when (game.mode) {
                        Mode.BOMB -> "Tap in the final second before zero. Too early, late or no tap means elimination. Pass the phone after each turn. The fuse gets shorter until only one player remains."
                        Mode.HAUNTED -> "Score in the last second of six rounds. The clock can freeze or change speed. Two misses end the run. " +
                            if (settings.jumpScares) "Expect sudden ghosts, sounds and vibrations according to your settings."
                            else "Jump scares are off. Switch them on in Settings for ghost distractions."
                        Mode.WATCHER -> "The eye opens when the timer disappears. Count silently and tap in the final second before zero. Darkness lasts longer each round. Survive six rounds with fewer than two misses."
                    }
                    Text(rules, fontFamily = barlow, fontSize = 19.sp, lineHeight = 24.sp, textAlign = TextAlign.Center)
                    Button(play, Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = game.mode.accent, contentColor = ink),
                        border = BorderStroke(2.dp, ink)) {
                        Label(if (game.bomb) "I’M READY" else "START", 28, headline = true)
                    }
                }
            }
            OutlinedButton(::back, border = BorderStroke(2.dp, fg)) {
                Label(if (game == null) "HOME" else "ALL MODES", 18, color = fg)
            }
        }
    }
}

@Composable
private fun ModeCard(title: String, description: String, background: Color, foreground: Color,
                     onClick: () -> Unit, emblem: @Composable (Modifier) -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(24.dp), border = BorderStroke(2.dp, ink),
        color = background, contentColor = foreground, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            emblem(Modifier.size(76.dp))
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(title, fontFamily = anton, fontSize = 23.sp)
                Text(description, fontFamily = barlow, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun DuelEmblem(modifier: Modifier) {
    Canvas(modifier) {
        scale(size.minDimension / 100f, pivot = Offset.Zero) {
            fun clock(center: Offset, face: Color, direction: Float) {
                drawCircle(ink, 29f, center)
                drawCircle(face, 24f, center)
                drawLine(ink, center, center + Offset(0f, -15f), 5f, StrokeCap.Round)
                drawLine(ink, center, center + Offset(direction * 11f, 5f), 5f, StrokeCap.Round)
                drawCircle(ink, 4f, center)
            }
            clock(Offset(31f, 36f), yellow, -1f)
            clock(Offset(69f, 64f), pink, 1f)
        }
    }
}

@Composable
internal fun ArcadeClock(game: Arcade, p: Play, model: PlayModel, settings: Settings) {
    val timer = model.time
    val r = p.round
    val mode = game.mode
    val ready = p.phase == Phase.READY
    val still = settings.reduced || !ValueAnimator.areAnimatorsEnabled()
    val dark by remember(r, ready) { derivedStateOf {
        mode == Mode.WATCHER && !ready && timer.longValue <= game.hiddenMs * 1000
    } }
    val scale = LocalScale.current
    Box(Modifier.fillMaxSize()) {
        Poster {
            Label(mode.title, 27, headline = true)
            Label(if (game.bomb) "${game.heading}  •  TURN ${game.turn}" else "${game.heading}   •   ${game.lives} ♥", 20)
            Box(Modifier.height((184 * scale).dp), contentAlignment = Alignment.Center) {
                when {
                    ready -> Label("READY?", 64, headline = true)
                    dark -> Label("COUNT…", 54, headline = true, color = mode.accent)
                    else -> Digits(120) { formatTime(timer.longValue) }
                }
            }
            Label(if (mode == Mode.WATCHER && !dark) "DARK AT  ${formatTime(game.hiddenMs * 1000)}" else game.cue, 19)
            Box(Modifier.fillMaxWidth().height((235 * scale).dp), contentAlignment = Alignment.Center) {
                Emblem(mode, Modifier.size(((if (dark) 230 else 195) * scale).dp), dark) {
                    if (ready || still || mode == Mode.WATCHER) 0f
                    else 1f - (timer.longValue / (1000f * r.curve.startMs)).coerceIn(0f, 1f)
                }
                if (!ready && settings.jumpScares && r.ghost != null) {
                    Ghost(r.ghost, model.elapsedMs, still, Modifier.size((186 * scale).dp)
                        .align(BiasAlignment(r.ghost.spot.x, r.ghost.spot.y)))
                }
            }
            Label(if (ready) "WAIT FOR THE CLOCK" else "TAP ANYWHERE", 19)
        }
    }
}

@Composable
private fun Emblem(mode: Mode, modifier: Modifier, awake: Boolean = true, progress: () -> Float = { 0f }) {
    Canvas(modifier) {
        val t = progress()
        val accent = mode.accent
        scale(size.minDimension / 100f, pivot = Offset.Zero) {
            when (mode) {
                Mode.BOMB -> {
                    drawRoundRect(ink, Offset(41f, 20f), Size(18f, 14f), CornerRadius(3f))
                    drawCircle(ink, 34f, Offset(50f, 60f))
                    drawArc(Color.White, 194f, 50f, false, Offset(23f,33f), Size(54f,54f),
                        style = Stroke(4f, cap = StrokeCap.Round))
                    val spark = Offset(50f + 32f * (1-t), 19f - 10f * (1-t))
                    drawLine(ink, Offset(50f, 22f), spark, 4f)
                    drawCircle(yellow, 8f, spark)
                    drawCircle(Color.White, 4f, spark)
                    for (x in listOf(42f, 58f)) drawCircle(if (t > .7f) red else yellow, 4f, Offset(x,60f))
                    drawArc(Color.White, 200f, 140f, false, Offset(40f,71f), Size(20f,14f), style = Stroke(3f))
                }
                Mode.HAUNTED -> {
                    val body = Path().apply {
                        moveTo(12f,88f)
                        lineTo(12f,46f)
                        cubicTo(12f,-6f,88f,-6f,88f,46f)
                        lineTo(88f,88f)
                        for (x in 88 downTo 32 step 19) quadraticTo(x-9.5f,66f,x-19f,88f)
                        close()
                    }
                    drawPath(body, accent)
                    drawCircle(ink, 29f, Offset(50f,44f))
                    rotate(360f * t, Offset(50f,44f)) {
                        drawLine(accent, Offset(50f,44f), Offset(50f,20f), 3f)
                    }
                    for (x in listOf(40f,60f)) drawOval(Color.White, Offset(x-3,36f), Size(6f,14f))
                    drawOval(pink, Offset(46f,54f), Size(8f,11f))
                }
                Mode.WATCHER -> {
                    for (n in 0..2) drawCircle(accent.copy(alpha=.1f+n*.07f), 49f-7*n, Offset(50f,50f), style = Stroke(1.2f))
                    val eye = Path().apply {
                        moveTo(4f,50f)
                        quadraticTo(50f,if (awake) -3f else 56f,96f,50f)
                        quadraticTo(50f,if (awake) 103f else 63f,4f,50f)
                    }
                    drawPath(eye, accent)
                    if (awake) {
                        drawCircle(ink, 21f, Offset(50f,50f))
                        drawCircle(red, 14f, Offset(50f,50f))
                        drawOval(ink, Offset(46f,37f), Size(8f,26f))
                        drawCircle(Color.White, 4f, Offset(57f,43f))
                    }
                }
            }
        }
    }
}
