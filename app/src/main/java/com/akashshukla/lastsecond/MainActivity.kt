package com.akashshukla.lastsecond

import android.os.Bundle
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.akashshukla.lastsecond.game.*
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
    val collection by model.progress.collectAsState()
    val loaded by model.loaded.collectAsState()
    val grid = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
    var library by rememberSaveable { mutableStateOf(false) }
    var stats by rememberSaveable { mutableStateOf(false) }
    var menu by rememberSaveable { mutableStateOf(false) }
    var active by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val effects = remember { Feedback(context) }
    DisposableEffect(effects) { onDispose { effects.release() } }
    LifecycleResumeEffect(Unit) {
        model.resume()
        active = true
        onPauseOrDispose { active = false }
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
                if (p.round.practice || (p.result.rating == Rating.LATE && p.run.lives > 0)) return@LaunchedEffect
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
    val window = (context as ComponentActivity).window
    SideEffect {
        val light = background != ink && background != blue
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }
    }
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
                Rays(p.run.combo)
            when (p?.phase) {
                null -> Home(settings, model::start, { menu = true }, { stats = true }, collection) { library = true }
                Phase.INTRO, Phase.READY, Phase.RUNNING -> Countdown(p, model, settings)
                Phase.RESULT -> Outcome(p, settings, model::next, model::home)
                Phase.GAME_OVER -> Summary(p, model::start, model::home)
            }
        }
    }
    if (menu) {
        fun close() {
            if (p != null) model.resume()
            menu = false
        }
        AlertDialog(onDismissRequest = ::close, containerColor = yellow,
            title = { Text(if (p == null) "SETTINGS" else "PAUSED", fontFamily = anton, fontSize = 34.sp) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Toggle("Sound", settings.audio) { model.preferences(settings.copy(audio = it)) }
                    Toggle("Vibration", settings.haptic) { model.preferences(settings.copy(haptic = it)) }
                    Toggle("Reduce motion", settings.reduced) { model.preferences(settings.copy(reduced = it)) }
                }
            }, confirmButton = { Button(onClick = ::close) { Text(if (p == null) "Done" else "Resume") } },
            dismissButton = { if (p != null) TextButton(onClick = { model.home(); menu = false }) { Text("End run") } })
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
fun Action(title: String, onClick: () -> Unit) {
    Button(onClick, Modifier.fillMaxWidth(.78f).heightIn(min = 52.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ink, contentColor = Color.White)) {
        Label(title, 36, headline = true)
    }
}

fun precision(us: Long?) = when {
    us == null -> "—"
    us in 1..999 -> "<1 ms"
    else -> "${us / 1000} ms"
}

@Composable
private fun Home(settings: Settings, start: () -> Unit, options: () -> Unit, stats: () -> Unit, collection: CollectionState, library: () -> Unit) = Poster {
    Box {
        Label("LAST\nSECOND", 92, Modifier.offset(y = 5.dp).rotate(-6f).clearAndSetSemantics {}, true, Color(0xffff8c13))
        Label("LAST\nSECOND", 92, Modifier.rotate(-6f), true)
    }
    Clock(false, Modifier.size((190 * LocalScale.current).dp))
    Action("PLAY", start)
    OutlinedButton(library, Modifier.fillMaxWidth(.78f), border = BorderStroke(2.dp,ink)) {
        Label("CHALLENGES   ${collection.discovered}/30    ★ ${collection.stars}",20,color=ink)
    }
    Label("BEST  ${settings.best}     •     CLOSEST  ${precision(settings.closest)}", 21)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(stats) {
            Label(if (settings.logging) "STATS • LOGGING P${settings.player}" else "STATS • OFF", 17, color = ink)
        }
        TextButton(options) { Label("SETTINGS", 17, color = ink) }
    }
}

@Composable
private fun Summary(p: Play, start: () -> Unit, home: () -> Unit) = Poster {
    Label("GAME OVER", 62, headline = true)
    Label(p.run.score.toString(), 84, headline = true)
    if (p.record) Label("★ NEW BEST ★", 27)
    Label("ROUNDS   ${p.round.number}     •     PERFECTS   ${p.perfects}", 22)
    Label("CLOSEST   ${precision(p.closest)}     •     COMBO   ×${p.combo}", 21)
    if (p.discoveries.isNotEmpty()) {
        Label("NEW CHALLENGES", 17)
        Text(p.discoveries.joinToString("  •  ") { it.title }, Modifier.fillMaxWidth(.86f),
            fontFamily=barlow,textAlign=TextAlign.Center,fontSize=(17*LocalScale.current).sp)
    }
    Label("MASTERY    ★  ${p.stars}/90", 20)
    Action("PLAY AGAIN", start)
    TextButton(home) { Label("HOME", 21, color = ink) }
}
