package com.akkiei.lastsecond

import android.os.Bundle
import java.time.LocalDate
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import android.animation.ValueAnimator
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.core.view.WindowCompat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.akkiei.lastsecond.game.*
import kotlinx.coroutines.isActive

val ink = Color(0xff17131f)
val red = Color(0xffff4b2e)
val yellow = Color(0xffffcb1f)
val mint = Color(0xff2be3a2)
val blue = Color(0xff2450f5)
val pink = Color(0xffff9acb)
val anton = FontFamily(Font(R.font.anton))
val barlow = FontFamily(Font(R.font.barlow_bold))

class MainActivity : ComponentActivity() {
    private val model by viewModels<PlayModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = ink, surfaceContainerHigh = yellow,
            onPrimary = Color.White, onSurface = ink, onSurfaceVariant = ink)) { LastSecond(model) } }
    }
}

@Composable
private fun LastSecond(model: PlayModel) {
    val state by model.play.collectAsState()
    val settings by model.settings.collectAsState()
    val p = state
    val savedDay by model.daily.collectAsState()
    var dailyDialog by rememberSaveable { mutableStateOf(false) }
    var today by remember { mutableLongStateOf(LocalDate.now().toEpochDay()) }
    val ads = rewardActions()
    val board = rememberClassicBoard()
    val startClassic = { model.start(board) }
    LaunchedEffect(p?.serial, p?.phase == Phase.GAME_OVER) {
        if (board != null && p?.phase == Phase.GAME_OVER) model.finishRankedRun(board, p)
    }
    val collection by model.progress.collectAsState()
    val loaded by model.loaded.collectAsState()
    val signInPromptDue by model.signInPromptDue.collectAsState()
    val grid = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
    var library by rememberSaveable { mutableStateOf(false) }
    var stats by rememberSaveable { mutableStateOf(false) }
    var menu by rememberSaveable { mutableStateOf(false) }
    var active by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val effects = remember { Feedback(context) }
    DisposableEffect(effects) { onDispose { effects.release() } }
    LifecycleResumeEffect(Unit) {
        today = LocalDate.now().toEpochDay()
        model.resume()
        active = true
        onPauseOrDispose { active = false }
    }
    LaunchedEffect(active, p == null) {
        while (active && p == null && isActive) {
            val now = java.time.ZonedDateTime.now()
            today = now.toLocalDate().toEpochDay()
            val midnight = now.toLocalDate().plusDays(1).atStartOfDay(now.zone)
            kotlinx.coroutines.delay(java.time.Duration.between(now, midnight).toMillis().coerceAtLeast(1))
        }
    }
    if (!loaded) return
    if (library && p == null) {
        Library(collection,settings,grid,model::practice) { library = false }
        return
    }
    if (stats && p == null) {
        BackHandler { stats = false }
        PlaytestStats(model, settings) { stats = false }
        return
    }
    BackHandler(p != null) {
        if (p?.phase == Phase.GAME_OVER || p?.round?.practice == true) model.home() else menu = true
    }
    val running = p != null && p.phase != Phase.GAME_OVER && p.phase != Phase.INTRO && !menu && active
    LaunchedEffect(running, p?.phase, p?.round) {
        if (!running) return@LaunchedEffect
        when (p.phase) {
            Phase.READY -> effects.ready(p.round.trick, model.settings.value)
            Phase.RESULT -> {
                checkNotNull(p.result)
                if (model.consumeFeedback(p.result)) effects.result(p.result, p.run.combo, model.settings.value)
                if (p.round.practice || (p.result.rating == Rating.LATE && p.run.lives > 0 && !p.lastDaily)) return@LaunchedEffect
            }
            else -> Unit
        }
        while (isActive) withFrameNanos {
            model.frame(it / 1_000_000)
            if (model.play.value?.phase == Phase.RUNNING)
                effects.tick(p.round, model.time.longValue, model.settings.value)
        }
    }

    val background = when (p?.phase) {
        Phase.INTRO, Phase.READY, Phase.RUNNING -> p.round.backdrop
        Phase.RESULT -> when (p.result?.rating) {
            Rating.PERFECT -> mint
            Rating.LATE -> red
            else -> yellow
        }
        else -> yellow
    }
    SystemBars(background)
    val tap = if (running && (p.phase == Phase.RUNNING ||
            p.phase == Phase.RESULT && !p.round.practice && p.result?.rating != Rating.LATE)) {
        Modifier.semantics {
            onClick(if (p.phase == Phase.RUNNING) "Stop timer" else "Continue") {
                model.down(android.os.SystemClock.uptimeMillis())
                true
            }
        }.pointerInput(p.phase, p.round.number) {
            awaitEachGesture { model.down(awaitFirstDown().uptimeMillis) }
        }
    } else Modifier
    BoxWithConstraints(Modifier.fillMaxSize().background(background).then(tap).safeDrawingPadding(),
        contentAlignment = Alignment.Center) {
        val k = minOf(maxWidth.value / 390, maxHeight.value / 800, 1.6f)
        val density = androidx.compose.ui.platform.LocalDensity.current
        CompositionLocalProvider(
            LocalScale provides k,
            LocalContentColor provides if (background == ink || background == blue) Color.White else ink,
            androidx.compose.ui.platform.LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(1.12f))
        ) {
            if (p?.phase == Phase.RESULT && p.result?.rating == Rating.PERFECT)
                Rays(p.run.combo, settings.reduced)
            when (p?.phase) {
                null -> Home(settings, startClassic, board, { menu = true }, { stats = true }, collection,
                    { library = true }, savedDay?.takeIf { it.day == today }) {
                    today = LocalDate.now().toEpochDay()
                    dailyDialog = true
                }
                Phase.INTRO, Phase.READY, Phase.RUNNING -> Countdown(p, model, settings)
                Phase.RESULT -> Outcome(p, settings, model::next, model::home)
                Phase.GAME_OVER -> Summary(p, startClassic, model::home,
                    ads.offer.takeIf { p.canContinue && p.round.number > 5 }) { model.rewarded(p.serial) }
            }
        }
    }
    if (p == null && !menu && !dailyDialog)
        SignInPrompt(signInPromptDue, board != null, model::signInPromptShown)
    if (dailyDialog && p == null) DailyDialog(today, savedDay, {
        dailyDialog = false
        model.startDaily()
    }) { dailyDialog = false }
    if (menu) {
        fun close() {
            if (p != null) model.resume()
            menu = false
        }
        AlertDialog(onDismissRequest = ::close, containerColor = yellow,
            title = { Text(if (p == null) "SETTINGS" else "PAUSED", fontFamily = anton, fontSize = 34.sp) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    if (p == null) rememberGamesProfile()?.let { ProfilePanel(it) }
                    ads.privacy?.let { TextButton(it) { Text("Ad privacy options") } }
                    Toggle("Sound", settings.audio) { model.preferences(settings.copy(audio = it)) }
                    Toggle("Vibration", settings.haptic) { model.preferences(settings.copy(haptic = it)) }
                    Toggle("Reduce motion", settings.reduced) { model.preferences(settings.copy(reduced = it)) }
                    if (p == null) PrivacyLink()
                }
            }, confirmButton = { Button(onClick = ::close) { Text(if (p == null) "Done" else "Resume") } },
            dismissButton = { if (p != null) TextButton(onClick = { model.home(); menu = false }) { Text(if (p.dailyDay != null) "Save & exit" else "End run") } })
    }
}

@Composable
private fun Toggle(label: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), fontFamily = barlow, fontSize = 20.sp)
        Switch(checked, onCheckedChange = change)
    }
}

val LocalScale = staticCompositionLocalOf { 1f }

@Composable
fun Label(value: String, size: Int, modifier: Modifier = Modifier, headline: Boolean = false,
          color: Color = LocalContentColor.current) {
    val font = (size * LocalScale.current).sp
    Text(value, modifier, color = color, fontFamily = if (headline) anton else barlow,
        fontSize = font, lineHeight = font * 1.08f, textAlign = TextAlign.Center, softWrap = false)
}

@Composable
fun Poster(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly, content = content)
}

@Composable
internal fun ButtonGlyph(resource: Int, size: Int = 23) {
    Icon(painterResource(resource), contentDescription = null,
        modifier = Modifier.size((size * LocalScale.current).dp))
    Spacer(Modifier.width((8 * LocalScale.current).dp))
}

@Composable
fun Action(title: String, onClick: () -> Unit, icon: Int? = null) {
    Button(onClick, Modifier.fillMaxWidth(.78f).heightIn(min = 52.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ink, contentColor = Color.White)) {
        if (icon != null) ButtonGlyph(icon, 30)
        Label(title, 36, headline = true)
    }
}

fun precision(us: Long?) = when {
    us == null -> "—"
    us in 1..999 -> "<1 ms"
    else -> "${us / 1000} ms"
}

@Composable
private fun Home(settings: Settings, start: () -> Unit, board: ClassicBoard?, options: () -> Unit, stats: () -> Unit, collection: CollectionState, library: () -> Unit,
                 saved: DailyProgress?, daily: () -> Unit) = Poster {
    Box {
        Label("LAST\nSECOND", 80, Modifier.offset(y = 5.dp).rotate(-6f).clearAndSetSemantics {}, true, Color(0xffff8c13))
        Label("LAST\nSECOND", 80, Modifier.rotate(-6f), true)
    }
    val motion = !settings.reduced && ValueAnimator.areAnimatorsEnabled()
    val tilt = if (motion) rememberInfiniteTransition(label="idle").animateFloat(-4f,4f,
        infiniteRepeatable(tween(950),RepeatMode.Reverse),label="rock") else null
    Clock(false, Modifier.size((161 * LocalScale.current).dp).graphicsLayer {
        rotationZ = tilt?.value ?: 0f
    })
    Action("PLAY", start, R.drawable.ic_play)
    Button(daily,Modifier.fillMaxWidth(.78f),border=BorderStroke(2.dp,ink),
        colors=ButtonDefaults.buttonColors(containerColor=mint,contentColor=ink)) {
        ButtonGlyph(R.drawable.ic_daily)
        Label(when {
            saved == null -> "DAILY CHALLENGE"
            saved.finished -> "DAILY   •   ${saved.run.score} PTS"
            else -> "RESUME DAILY   •   ${saved.completed}/10"
        },21,headline=true)
    }
    OutlinedButton(library, Modifier.fillMaxWidth(.78f), border = BorderStroke(2.dp,ink),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
        ButtonGlyph(R.drawable.ic_challenges)
        Label("CHALLENGES   ${collection.discovered}/30    ★ ${collection.stars}",19,color=ink)
    }
    if (board != null) LeaderboardButton(board)
    Label("BEST  ${settings.best}     •     CLOSEST  ${precision(settings.closest)}", 21)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(stats) {
            ButtonGlyph(R.drawable.ic_stats)
            Label(if (settings.logging) "STATS • LOGGING P${settings.player}" else "STATS • OFF", 17, color = ink)
        }
        TextButton(options) {
            ButtonGlyph(R.drawable.ic_settings)
            Label("SETTINGS", 17, color = ink)
        }
    }
}

@Composable
private fun Summary(p: Play, start: () -> Unit, home: () -> Unit,
                    offer: ((() -> Unit) -> Unit)?, grant: () -> Unit) = Poster {
    Label(if (p.dailyDay == null) "GAME OVER" else "DAILY SCORE", 52, headline = true)
    Label(p.run.score.toString(), 84, headline = true)
    if (p.record) Label("★ NEW BEST ★", 27)
    Label("ROUNDS   ${p.round.number}     •     PERFECTS   ${p.perfects}", 22)
    Label("CLOSEST   ${precision(p.closest)}     •     COMBO   ×${p.combo}", 21)
    if (p.discoveries.isNotEmpty()) {
        Label("NEW CHALLENGES", 17)
        Text(p.discoveries.joinToString("  •  ") { it.title }, Modifier.fillMaxWidth(.86f),
            fontFamily=barlow,textAlign=TextAlign.Center,fontSize=(17*LocalScale.current).sp)
    }
    if (p.dailyDay == null) {
        Label("MASTERY    ★  ${p.stars}/90", 20)
        Action("PLAY AGAIN", start)
    } else Label("NEXT CHALLENGE AT MIDNIGHT", 19)
    Row {
        ShareScore(CardScore(p.day,p.run.score,p.closest,p.round.number,p.perfects,p.dailyDay != null,p.continued))
        TextButton(home) { Label("HOME", 20, color = ink) }
    }
    if (p.canContinue && p.round.number > 5 && BuildConfig.BUILD_TYPE == "adsTest") {
        Box(Modifier.height(56.dp)) {
            if (offer != null) OutlinedButton({ offer(grant) },border=BorderStroke(2.dp,ink)) {
                Label("WATCH AD FOR 1 EXTRA LIFE",17,color=ink)
            }
        }
    }
}

@Composable
fun SystemBars(background: Color) {
    val window = androidx.activity.compose.LocalActivity.current?.window ?: return
    SideEffect {
        val light = background != ink && background != blue
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }
    }
}
