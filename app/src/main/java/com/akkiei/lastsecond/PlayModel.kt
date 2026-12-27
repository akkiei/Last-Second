package com.akkiei.lastsecond

import android.app.Application
import android.net.Uri
import com.akkiei.lastsecond.telemetry.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import androidx.compose.runtime.LongState
import androidx.compose.runtime.mutableLongStateOf
import android.content.Context
import android.os.SystemClock.uptimeMillis
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.akkiei.lastsecond.game.*
import com.akkiei.lastsecond.game.Run
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.IOException

private val Context.store by preferencesDataStore("records")
private val dailyKey = stringPreferencesKey("daily_v1")
private val high = intPreferencesKey("high")
private val close = longPreferencesKey("close")
private val sound = booleanPreferencesKey("sound")
private val musicKey = booleanPreferencesKey("music")
private val vibrate = booleanPreferencesKey("vibrate")
private val weeklyClassic = stringPreferencesKey("weekly_classic_v1")
private val weekKey = longPreferencesKey("week_monday")
private val topClassic = stringPreferencesKey("top_classic_v1")
private val reduce = booleanPreferencesKey("reduce")

private val jumpKey = booleanPreferencesKey("jump_scares")
private val recording = booleanPreferencesKey("record_playtests")
private val slot = intPreferencesKey("tester_slot")
private val promptRuns = intPreferencesKey("sign_in_prompt_runs")
private val promptsShown = intPreferencesKey("sign_in_prompts_shown")

private fun Preferences.promptSchedule() = PromptSchedule(this[promptRuns] ?: 0, this[promptsShown] ?: 0)
private fun MutablePreferences.write(schedule: PromptSchedule) {
    this[promptRuns] = schedule.runs
    this[promptsShown] = schedule.shown
}

data class Settings(val best: Int = 0, val closest: Long? = null, val audio: Boolean = true,
                    val haptic: Boolean = true, val reduced: Boolean = false,
                    val logging: Boolean = false, val player: Int = 1, val topRuns: List<ClassicResult> = emptyList(),
                    val music: Boolean = true, val jumpScares: Boolean = true,
                    val week: Long? = null, val weeklyRuns: List<ClassicResult> = emptyList())

data class Play(val round: Round, val phase: Phase, val run: Run, val result: Result?,
                val perfects: Int, val combo: Int, val closest: Long?, val record: Boolean,
                val discoveries: List<Trick> = emptyList(), val stars: Int = 0, val dailyDay: Long? = null,
                val canContinue: Boolean = false, val continued: Boolean = false,
                val day: Long = 0, val serial: Long = 0, val needsNextButton: Boolean = false,
                val stoppedAt: Long? = null, val bestGhost: Long? = null, val insight: String? = null,
                val timing: Timing = Timing())

class PlayModel(app: Application) : AndroidViewModel(app) {
    private val store = app.store
    val settings = store.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { Settings(it[high] ?: 0, it[close], it[sound] ?: true, it[vibrate] ?: true, it[reduce] ?: false,
            it[recording] ?: (BuildConfig.BUILD_TYPE == "playtest"), it[slot] ?: 1, ClassicResult.decode(it[topClassic]),
            it[musicKey] ?: it[sound] ?: true, it[jumpKey] ?: true, it[weekKey], ClassicResult.decode(it[weeklyClassic])) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, Settings(music = false))

    val signInPromptDue = store.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it.promptSchedule().due }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun signInPromptShown() = save { it.write(it.promptSchedule().afterPrompt()) }

    fun preferences(s: Settings) = save {
        it[musicKey] = s.music
        it[jumpKey] = s.jumpScares
        it[sound] = s.audio
        it[vibrate] = s.haptic
        it[reduce] = s.reduced
    }

    private val history = History(app.noBackupFilesDir.resolve("attempts.db"))
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val historyIO = Dispatchers.IO.limitedParallelism(1)
    private val records = MutableStateFlow<List<Observation>>(emptyList())
    val observations = records.asStateFlow()
    val notice = MutableStateFlow<String?>(null)
    private var recorder: Recorder? = null

    private fun onHistory(action: () -> Unit) {
        viewModelScope.launch(historyIO) {
            try { action() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { notice.value = "Could not access playtest data." }
        }
    }

    fun logging(enabled: Boolean) = save { it[recording] = enabled }
    fun selectPlayer(player: Int) {
        require(player in 1..5)
        records.value = emptyList()
        save { it[slot] = player }
    }

    fun loadHistory(player: Int) = onHistory {
        val rows = history.read(player)
        if (player == settings.value.player) records.value = rows
    }

    fun clearHistory(player: Int) = onHistory {
        history.clear(player)
        if (player == settings.value.player) records.value = emptyList()
        notice.value = "Tester $player history cleared."
    }

    fun exportHistory(player: Int, uri: Uri) = onHistory {
        val resolver = getApplication<Application>().contentResolver
        checkNotNull(resolver.openOutputStream(uri, "wt")).bufferedWriter().use { history.export(player, it) }
        notice.value = "Saved tester $player CSV."
    }

    private fun record(game: GameEngine) {
        val row = recorder?.snapshot(game, settings.value) ?: return
        onHistory { history.record(row) }
    }

    private fun save(change: (MutablePreferences) -> Unit) {
        viewModelScope.launch {
            try { store.edit { change(it) } }
            catch (e: IOException) { android.util.Log.w("Records", "Save failed", e) }
        }
    }

    private var serial = 0L
    private var runDay = java.time.LocalDate.now().toEpochDay()
    private val calendar = MutableStateFlow<DailyProgress?>(null)
    val daily = calendar.asStateFlow()

    fun startDaily() {
        val today = java.time.LocalDate.now().toEpochDay()
        val previous = calendar.value
        if (engine != null || !loaded.value || (previous != null && previous.day > today)) return
        val attempt = previous?.takeIf { it.day == today } ?: DailyProgress(today)
        if (attempt.finished) return
        calendar.value = attempt
        save { it[dailyKey] = attempt.encode() }
        serial++
        runDay = today
        recorder = null
        discoveries.clear()
        engine = dailyEngine(uptimeMillis(), attempt)
        update {}
    }

    internal fun event(runSerial: Long, event: RunEvent) {
        val runId = recorder?.runId ?: return
        val play = screen.value ?: return
        if (play.serial != runSerial || play.phase != Phase.GAME_OVER || !settings.value.logging) return
        onHistory { history.event(runId, play.round.number, event) }
    }

    fun rewarded(runSerial: Long) {
        val play = screen.value ?: return
        if (play.serial != runSerial || !play.canContinue || play.round.number <= 5) return
        event(runSerial, RunEvent.RESUMED)
        update { revive(uptimeMillis()) }
    }

    private val collection = MutableStateFlow(CollectionState())
    val progress = collection.asStateFlow()
    private var deck = RoundPicker()
    private val discoveries = mutableListOf<Trick>()
    val loaded = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            val saved = store.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }
                .first()
            collection.value = saved.progress()
            calendar.value = DailyProgress.decode(saved[dailyKey])
            loaded.value = true
        }
    }

    private fun complete(game: GameEngine) {
        if (game.round.practice) return
        if (game.dailyDay != null) {
            val summary = game.checkpoint()
            calendar.value = summary
            save { it[dailyKey] = summary.encode() }
            return
        }
        record(game)
        val t = game.round.trick
        val records = collection.value.records.toMutableMap()
        if (game.round.boss == null && t != Trick.PLAIN) {
            if (t !in records) discoveries += t
            val mastery = (records[t] ?: Mastery()).after(game.round, checkNotNull(game.result))
            records[t] = mastery
            deck.learned(t, mastery)
        }
        val snapshot = deck.progress(records)
        collection.value = snapshot
        save { it.writeProgress(snapshot) }
    }

    val arcade = MutableStateFlow<Arcade?>(null)

    fun playArcade() {
        val match = arcade.value ?: return
        if (engine != null || match.done) return
        recorder = null
        rankedRun = null
        discoveries.clear()
        val round = match.round()
        engine = GameEngine(uptimeMillis()) { round }
        update {}
    }

    fun advanceArcade() {
        val game = engine ?: return
        val match = arcade.value ?: return
        if (game.phase != Phase.RESULT || game.elapsedMs(uptimeMillis()) < 400) return
        val next = match.after(checkNotNull(game.result))
        home()
        arcade.value = next
        if (!next.bomb && !next.done) playArcade()
    }

    val duel = MutableStateFlow<Duel?>(null)

    // Keep the completed handoff in this activity session until a new match is requested.
    private var handoff: Duel? = null

    fun openDuel() {
        duel.value = handoff ?: Duel.fresh()
    }

    fun newDuel() {
        handoff = null
        openDuel()
    }

    fun leaveTurn() {
        val lobby = handoff ?: duel.value?.copy(taps = emptyList())
        home()
        duel.value = lobby
    }

    fun beginTurn(match: Duel) {
        check(!match.done)
        duel.value = match
        recorder = null
        rankedRun = null
        discoveries.clear()
        val round = match.rounds[match.taps.size]
        engine = GameEngine(uptimeMillis()) { round }
        update {}
    }

    fun finishTurn() {
        val game = engine ?: return
        val match = duel.value ?: return
        if (game.phase != Phase.RESULT || game.elapsedMs(uptimeMillis()) < 400) return
        val updated = match.record(game.tapElapsedMs)
        if (updated.done) {
            home()
            handoff = updated
            duel.value = updated
        } else beginTurn(updated)
    }

    fun practice(r: Round) {
        recorder = null
        discoveries.clear()
        val practiceRound = r.copy(introduction = false, practice = true)
        val scares = if (r.ghost != null) JumpScares() else null
        engine = GameEngine(uptimeMillis()) { scares?.schedule(practiceRound) ?: practiceRound }
        update {}
    }

    fun acknowledge() = update { acknowledge(uptimeMillis()) }

    private var engine: GameEngine? = null
    private var baseline = 0
    private val screen = MutableStateFlow<Play?>(null)
    val play = screen.asStateFlow()
    private val timer = mutableLongStateOf(0L)
    val time: LongState = timer
    private val elapsed = mutableLongStateOf(0L)
    val elapsedMs: LongState = elapsed

    private var lastPlayed: Result? = null

    fun consumeFeedback(result: Result): Boolean {
        if (lastPlayed === result) return false
        lastPlayed = result
        return true
    }

    private var rankedRun: RankedRun? = null
    private var priorBest: Long? = null
    private var previousFinish: ClassicResult? = null

    internal fun finishRankedRun(board: ClassicBoard, play: Play) {
        if (play.serial != serial) return
        rankedRun?.finish(board, play)
        rankedRun = null
    }

    internal fun start(board: ClassicBoard? = null) {
        event(serial, RunEvent.PLAY_AGAIN)
        previousFinish = null
        rankedRun = board?.let { RankedRun(it) }
        serial++
        runDay = java.time.LocalDate.now().toEpochDay()
        recorder = settings.value.let { if (it.logging) Recorder(it.player) else null }
        baseline = settings.value.best
        discoveries.clear()
        deck = RoundPicker(initial = progress.value, today = runDay, adaptive = board == null)
        val scares = JumpScares(kotlin.random.Random(kotlin.random.Random.nextInt()))
        engine = GameEngine(uptimeMillis()) { previous ->
            val round = deck.next(previous)
            if (settings.value.jumpScares) scares.decorate(round) else round
        }
        update {}
    }

    fun home() {
        arcade.value = null
        duel.value = null
        rankedRun = null
        engine?.let { if (it.result == null) record(it) }
        recorder = null
        engine = null
        screen.value = null
    }

    fun resume() = update {
        if (phase == Phase.RUNNING) recorder?.restart()
        resume(uptimeMillis())
    }
    fun frame(now: Long) {
        val game = engine ?: return
        val phase = game.phase
        game.frame(now)
        if (phase != game.phase) update {}
        if (game.phase == Phase.RUNNING) {
            timer.longValue = game.remainingUs(now)
            elapsed.longValue = game.elapsedMs(now)
        }
    }

    fun down(t: Long) = update { tap(t, uptimeMillis()) }
    fun next() = update { nextButton(uptimeMillis()) }

    private inline fun update(action: GameEngine.() -> Unit) {
        val game = engine ?: return
        // frame() can finish a timeout before calling update. Compare with the last published state.
        val old = screen.value?.result
        val wasOver = screen.value?.phase == Phase.GAME_OVER
        game.action()
        with(game) {
            if (phase == Phase.INTRO || phase == Phase.READY) timer.longValue = round.curve.startMs * 1000
            if (old == null && result != null) {
                priorBest = if (round.practice || dailyDay != null || round.boss != null) null
                    else if (round.trick == Trick.PLAIN) settings.value.closest
                    else collection.value.records[round.trick]?.bestUs
                complete(game)
            }
            if (!wasOver && phase == Phase.GAME_OVER && !round.practice) {
                val entry = if (dailyDay == null) ClassicResult(run.score, round.number, perfects, continued) else null
                val week = monday(runDay)
                val previous = previousFinish
                previousFinish = entry
                val countPrompt = !continued
                save { prefs ->
                    if (countPrompt) prefs.write(prefs.promptSchedule().afterRun())
                    if (entry != null) {
                        prefs[topClassic] = entry.insertInto(prefs[topClassic], previous)
                        val saved = prefs[weeklyClassic].takeIf { prefs[weekKey] == week }
                        prefs[weeklyClassic] = entry.insertInto(saved, previous)
                        prefs[weekKey] = week
                    }
                }
            }
            if (!round.practice && dailyDay == null && old == null && result != null && (run.score > settings.value.best ||
                    (closestUs ?: Long.MAX_VALUE) < (settings.value.closest ?: Long.MAX_VALUE))) {
                val score = run.score
                val precision = closestUs
                save { p ->
                    p[high] = maxOf(score, p[high] ?: 0)
                    precision?.let { p[close] = minOf(it, p[close] ?: it) }
                }
            }
            screen.value = Play(round, phase, run, result, perfects, bestCombo, closestUs, !round.practice && dailyDay == null && run.score > baseline,
                discoveries.toList(), progress.value.stars, dailyDay, canContinue,
                continued, runDay, serial, phase == Phase.RESULT && needsNextButton,
                tapElapsedMs, priorBest, if (phase == Phase.GAME_OVER && dailyDay == null)
                    collection.value.tip() else null, timing)
            if (!wasOver && canContinue && round.number > 5) {
                event(serial, if (BuildConfig.ADS_ENABLED) RunEvent.ELIGIBLE else RunEvent.ADS_OFF)
            }
        }
    }
}
